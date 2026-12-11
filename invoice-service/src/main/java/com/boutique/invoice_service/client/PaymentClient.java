package com.boutique.invoice_service.client;
import com.boutique.invoice_service.dto.PaymentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
@FeignClient(name = "payment-service")
public interface PaymentClient {
    @GetMapping("/api/payments/order/{orderId}") PaymentDto getPayment(@PathVariable("orderId") Long orderId);
}