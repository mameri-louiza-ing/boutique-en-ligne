package com.boutique.invoice_service.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerDto(Long id, String firstName, String lastName) {}