package com.example.inventory.controller;
import com.example.inventory.entity.*;
import com.example.inventory.service.*;
import com.example.inventory.dto.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.*;
@Controller public class WebController {
    final InventoryService s;
    public WebController(InventoryService s) {
        this.s=s;
    }
    // Read records or display a page.
    @GetMapping("/") String home() {
        return "redirect:/items";
    }
    // Read records or display a page.
    @GetMapping("/items") String items(Model m) {
        m.addAttribute("items",s.items());
        m.addAttribute("types",s.types());
        return "items";
    }
    // Read records or display a page.
    @GetMapping("/items/{id}") String item(@PathVariable Long id,Model m) {
        m.addAttribute("edit",s.item(id));
        return items(m);
    }
    // Handle a create or form submission.
    @PostMapping("/items/save") String save(@RequestParam(required=false) Long id,@RequestParam String name,@RequestParam Long itemTypeId,@RequestParam LocalDate purchaseDate,@RequestParam Integer stockAvailable,@RequestParam Boolean active) {
        s.saveItem(id,new ItemInput(name,itemTypeId,purchaseDate,stockAvailable,active));
        return "redirect:/items";
    }
    // Handle a create or form submission.
    @PostMapping("/items/{id}/delete") String delete(@PathVariable Long id) {
        s.deleteItem(id);
        return "redirect:/items";
    }
    // Read records or display a page.
    @GetMapping("/types") String types(Model m) {
        m.addAttribute("types",s.types());
        return "types";
    }
    // Handle a create or form submission.
    @PostMapping("/types/save") String type(@RequestParam(required=false) Long id,@RequestParam String name) {
        s.saveType(id,name);
        return "redirect:/types";
    }
    // Handle a create or form submission.
    @PostMapping("/types/{id}/delete") String deleteType(@PathVariable Long id) {
        s.deleteType(id);
        return "redirect:/types";
    }
    // Read records or display a page.
    @GetMapping("/purchases") String purchases(Model m) {
        m.addAttribute("purchases",s.purchases());
        return "purchases";
    }
    // Read records or display a page.
    @GetMapping({"/orders/new","/orders/{id}"}) String order(@PathVariable(required=false) Long id,Model m) {
        Map<Long,Integer> quantities=new HashMap<>();
        if(id!=null) {
            m.addAttribute("order",s.purchase(id));
            for(PurchaseItem l:s.details(id))quantities.put(l.item.id,l.quantity);
        }
        List<Item> choices=new ArrayList<>();
        for(Item i:s.items())if(i.active||quantities.containsKey(i.id))choices.add(i);
        m.addAttribute("items",choices);
        m.addAttribute("quantities",quantities);
        return "order";
    }
    // Handle a create or form submission.
    @PostMapping("/orders/save") String orderSave(@RequestParam(required=false) Long id,@RequestParam LocalDate purchaseDate,@RequestParam Map<String,String> fields) {
        List<LineInput> lines=new ArrayList<>();
        for(var e:fields.entrySet())if(e.getKey().startsWith("qty_")) {
            try {
                int q=e.getValue().isBlank()?0:Integer.parseInt(e.getValue());
                if(q!=0)lines.add(new LineInput(Long.parseLong(e.getKey().substring(4)),q));
            }
            catch(NumberFormatException ex) {
                throw InventoryService.bad("Invalid quantity");
            }
        }
        Purchase p=s.saveOrder(id,new OrderInput(purchaseDate,lines));
        return "redirect:/purchases/"+p.id;
    }
    // Read records or display a page.
    @GetMapping("/purchases/{id}") String details(@PathVariable Long id,Model m) {
        m.addAttribute("order",s.purchase(id));
        m.addAttribute("lines",s.details(id));
        return "details";
    }
}
