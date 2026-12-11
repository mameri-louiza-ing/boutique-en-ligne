package com.boutique.notification_service.client;
import com.boutique.notification_service.dto.StatusDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
@FeignClient(name = "delivery-service")
public interface DeliveryClient {
    @GetMapping("/api/deliveries") List<StatusDto> getDeliveries();
}