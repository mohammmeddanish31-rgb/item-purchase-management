package com.example.inventory.dto;
import java.time.LocalDate;
import java.util.List;
// Request data transferred from the controller to the service.
public record OrderInput(LocalDate purchaseDate,List<LineInput> items) {
}
