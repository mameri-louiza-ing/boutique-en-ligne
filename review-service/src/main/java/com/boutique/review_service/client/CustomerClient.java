package com.boutique.review_service.client;

import com.boutique.review_service.dto.ReferenceDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
public interface CustomerClient {
    @GetMapping("/api/customers/{id}")
    ReferenceDto getCustomer(@PathVariable("id") Long id);
}