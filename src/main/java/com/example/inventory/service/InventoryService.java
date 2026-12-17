package com.example.inventory.service;
import com.example.inventory.entity.*;
import com.example.inventory.repository.*;
import com.example.inventory.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.*;
import java.util.*;
// All stock and purchase writes succeed or roll back together.
@Service @Transactional public class InventoryService {
    final ItemTypeRepository types;
    final ItemRepository items;
    final PurchaseRepository purchases;
    final PurchaseItemRepository lines;
    public InventoryService(ItemTypeRepository t,ItemRepository i,PurchaseRepository p,PurchaseItemRepository l) {
        types=t;
        items=i;
        purchases=p;
        lines=l;
    }
    public static ResponseStatusException bad(String m) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,m);
    }
    public static ResponseStatusException missing(String m) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND,m);
    }
    public static ResponseStatusException conflict(String m) {
        return new ResponseStatusException(HttpStatus.CONFLICT,m);
    }
    public List<ItemType> types() {
        return types.findAll();
    }
    public List<Item> items() {
        return items.joined();
    }
    public List<Purchase> purchases() {
        return purchases.findAll();
    }
    public Item item(Long id) {
        return items.findById(id).orElseThrow(()->missing("Item not found"));
    }
    public Purchase purchase(Long id) {
        return purchases.findById(id).orElseThrow(()->missing("Purchase not found"));
    }
    public List<PurchaseItem> details(Long id) {
        purchase(id);
        return lines.details(id);
    }
    public ItemType saveType(Long id,String name) {
        if(name==null||name.isBlank()||name.length()>120)throw bad("Valid type name is required");
        ItemType t=id==null?new ItemType():types.findById(id).orElseThrow(()->missing("Type not found"));
        t.typeName=name.trim();
        return types.save(t);
    }
    public void deleteType(Long id) {
        if(!types.existsById(id))throw missing("Type not found");
        if(items.existsByItemTypeId(id))throw conflict("Type is in use");
        types.deleteById(id);
    }
    public Item saveItem(Long id,ItemInput d) {
        if(d==null||d.name()==null||d.name().isBlank()||d.name().length()>120)throw bad("Item name is required (max 120 characters)");
        if(d.itemTypeId()==null)throw bad("Invalid item type");
        if(d.purchaseDate()==null||d.stockAvailable()==null||d.stockAvailable()<0||d.active()==null)throw bad("Date, nonnegative stock and status required");
        Item i=id==null?new Item():items.locked(id).orElseThrow(()->missing("Item not found"));
        i.itemType=types.findById(d.itemTypeId()).orElseThrow(()->bad("Invalid item type"));
        i.name=d.name().trim();
        i.purchaseDate=d.purchaseDate();
        i.stockAvailable=d.stockAvailable();
        i.active=d.active();
        i.updatedAt=LocalDateTime.now();
        if(id==null)i.createdAt=i.updatedAt;
        return items.save(i);
    }
    // Preserve items that have ever appeared in a purchase.
    public void deleteItem(Long id) {
        Item i=items.locked(id).orElseThrow(()->missing("Item not found"));
        if(lines.existsByItemId(id)||i.everPurchased) {
            i.active=false;
            i.updatedAt=LocalDateTime.now();
        }
        else items.delete(i);
    }
    // Create or update a purchase atomically.
    public Purchase saveOrder(Long id,OrderInput d) {
        if(d==null||d.purchaseDate()==null||d.items()==null||d.items().isEmpty())throw bad("Date and at least one item required");
        // Reject duplicate item IDs and invalid quantities.
        Map<Long,Integer> next=new TreeMap<>();
        for(LineInput l:d.items()) {
            if(l==null||l.itemId()==null||l.quantity()==null||l.quantity()<=0)throw bad("Quantity must be greater than zero and item required");
            if(next.putIfAbsent(l.itemId(),l.quantity())!=null)throw bad("Duplicate item");
        }
        Purchase p=id==null?new Purchase():purchases.locked(id).orElseThrow(()->missing("Purchase not found"));
        Map<Long,PurchaseItem> old=new HashMap<>();
        if(id!=null)for(PurchaseItem l:lines.details(id))old.put(l.item.id,l);
        // Lock items in consistent ID order to reduce deadlock risk.
        Set<Long> ids=new TreeSet<>(next.keySet());
        ids.addAll(old.keySet());
        Map<Long,Item> locked=new HashMap<>();
        for(Long itemId:ids) {
            Item i=items.locked(itemId).orElseThrow(()->missing("Item not found"));
            int before=old.containsKey(itemId)?old.get(itemId).quantity:0;
            int after=next.getOrDefault(itemId,0);
            if(after>before&&!i.active)throw conflict("Item is inactive: "+i.name);
            // Restore old quantity and deduct the new quantity.
            long stock=(long)i.stockAvailable+before-after;
            if(stock<0)throw conflict("Insufficient stock for "+i.name+"; available: "+i.stockAvailable);
            if(stock>Integer.MAX_VALUE)throw conflict("Stock limit exceeded");
            if(after>0)i.everPurchased=true;
            i.stockAvailable=(int)stock;
            i.updatedAt=LocalDateTime.now();
            locked.put(itemId,i);
        }
        // Persist the order header and its individual lines.
        p.purchaseDate=d.purchaseDate();
        p.updatedAt=LocalDateTime.now();
        if(id==null) {
            p.createdAt=p.updatedAt;
            p.orderId="PO-"+UUID.randomUUID();
        }
        p=purchases.save(p);
        for(Long itemId:ids) {
            PurchaseItem l=old.get(itemId);
            if(!next.containsKey(itemId)) {
                lines.delete(l);
                continue;
            }
            if(l==null) {
                l=new PurchaseItem();
                l.purchase=p;
                l.item=locked.get(itemId);
                l.createdAt=LocalDateTime.now();
            }
            l.quantity=next.get(itemId);
            lines.save(l);
        }
        return p;
    }
}
