package com.boutique.notification_service.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record StatusDto(Long orderId, String status) {}