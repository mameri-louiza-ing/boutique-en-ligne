package com.boutique.notification_service.client;
import com.boutique.notification_service.dto.OrderDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
@FeignClient(name = "order-service")
public interface OrderClient {
    @GetMapping("/orders") List<OrderDto> getOrders();
}