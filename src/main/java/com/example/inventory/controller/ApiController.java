package com.example.inventory.controller;
import com.example.inventory.entity.*;
import com.example.inventory.service.*;
import com.example.inventory.dto.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api") public class ApiController {
    final InventoryService s;
    public ApiController(InventoryService s) {
        this.s=s;
    }
    // Read records or display a page.
    @GetMapping("/items") Object items() {
        return s.items();
    }
    // Read records or display a page.
    @GetMapping("/items/{id}") Object item(@PathVariable Long id) {
        return s.item(id);
    }
    // Handle a create or form submission.
    @PostMapping("/items") Object create(@RequestBody ItemInput d) {
        return s.saveItem(null,d);
    }
    // Update an existing record.
    @PutMapping("/items/{id}") Object update(@PathVariable Long id,@RequestBody ItemInput d) {
        return s.saveItem(id,d);
    }
    // Delete only where business rules allow.
    @DeleteMapping("/items/{id}") void delete(@PathVariable Long id) {
        s.deleteItem(id);
    }
    // Read records or display a page.
    @GetMapping("/item-types") Object types() {
        return s.types();
    }
    // Handle a create or form submission.
    @PostMapping("/item-types") Object type(@RequestBody TypeInput d) {
        return s.saveType(null,d.typeName());
    }
    // Update an existing record.
    @PutMapping("/item-types/{id}") Object typeUpdate(@PathVariable Long id,@RequestBody TypeInput d) {
        return s.saveType(id,d.typeName());
    }
    // Delete only where business rules allow.
    @DeleteMapping("/item-types/{id}") void typeDelete(@PathVariable Long id) {
        s.deleteType(id);
    }
    // Read records or display a page.
    @GetMapping("/purchases") Object purchases() {
        return s.purchases();
    }
    // Read records or display a page.
    @GetMapping("/purchases/{id}") Object details(@PathVariable Long id) {
        return Map.of("purchase",s.purchase(id),"items",s.details(id));
    }
    // Handle a create or form submission.
    @PostMapping("/purchases") Object order(@RequestBody OrderInput d) {
        return s.saveOrder(null,d);
    }
    // Update an existing record.
    @PutMapping("/purchases/{id}") Object orderUpdate(@PathVariable Long id,@RequestBody OrderInput d) {
        return s.saveOrder(id,d);
    }
}
