package com.boutique.review_service.client;

import com.boutique.review_service.dto.ReferenceDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service")
public interface ProductClient {
    @GetMapping("/products/{id}")
    ReferenceDto getProduct(@PathVariable("id") Long id);
}