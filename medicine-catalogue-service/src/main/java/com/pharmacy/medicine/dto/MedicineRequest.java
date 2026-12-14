package com.pharmacy.medicine.dto;
import jakarta.validation.constraints.NotBlank;
public record MedicineRequest(@NotBlank String name, String brand, String genericName, String description,
                              String dosageForm, String strength, @NotBlank String categoryName,
                              String manufacturerName, String manufacturerCountry) {}
