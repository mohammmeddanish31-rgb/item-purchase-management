package com.example.inventory.dto;
import java.time.LocalDate;
import java.util.List;
// Request data transferred from the controller to the service.
public record LineInput(Long itemId,Integer quantity) {
}
