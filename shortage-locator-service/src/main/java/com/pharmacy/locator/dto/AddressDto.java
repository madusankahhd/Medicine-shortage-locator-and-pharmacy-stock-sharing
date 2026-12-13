package com.pharmacy.locator.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AddressDto(String street, String city, String district, String postalCode) {
}
