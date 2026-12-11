package com.boutique.notification_service.service;
import com.boutique.notification_service.client.*;
import com.boutique.notification_service.dto.*;
import com.boutique.notification_service.entity.*;
import com.boutique.notification_service.repository.NotificationRepository;
import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.function.Supplier;
@Service
public class NotificationService {
    private final NotificationRepository repository;
    private final OrderClient orderClient;
    private final PaymentClient paymentClient;
    private final DeliveryClient deliveryClient;
    public NotificationService(NotificationRepository repository, OrderClient orderClient,
            PaymentClient paymentClient, DeliveryClient deliveryClient) {
        this.repository = repository;
        this.orderClient = orderClient;
        this.paymentClient = paymentClient;
        this.deliveryClient = deliveryClient;
    }
    public List<Notification> getAll() { return repository.findAllByOrderByIdDesc(); }
    public List<Notification> getByCustomer(Long id) { return repository.findByCustomerIdOrderByIdDesc(id); }
    private <T> List<T> fetch(Supplier<List<T>> call, String name) {
        try {
            List<T> result = call.get();
            if (result == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, name + " : reponse invalide");
            return result;
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, name + " indisponible", e);
        }
    }
    public List<Notification> sync(Long orderId) {
        if (orderId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant invalide");
        OrderDto order = fetch(orderClient::getOrders, "Order-service").stream()
            .filter(o -> orderId.equals(o.id())).findFirst().orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
        if (!"CONFIRMED".equals(order.status()) || order.customerId() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Commande non confirmee ou invalide");
        }
        List<StatusDto> payments = fetch(paymentClient::getPayments, "Payment-service");
        List<StatusDto> deliveries = fetch(deliveryClient::getDeliveries, "Delivery-service");
        add(order, NotificationType.ORDER_CONFIRMED, "Votre commande #" + orderId + " est confirmee.");
        for (StatusDto payment : payments) {
            if (!orderId.equals(payment.orderId())) continue;
            if ("PAID".equals(payment.status())) add(order, NotificationType.PAYMENT_PAID, "Paiement de la commande #" + orderId + " accepte (simulation).");
            if ("FAILED".equals(payment.status())) add(order, NotificationType.PAYMENT_FAILED, "Paiement de la commande #" + orderId + " refuse (simulation).");
        }
        for (StatusDto delivery : deliveries) {
            if (!orderId.equals(delivery.orderId())) continue;
            if ("SHIPPED".equals(delivery.status())) add(order, NotificationType.DELIVERY_SHIPPED, "Votre commande #" + orderId + " est expediee.");
            if ("DELIVERED".equals(delivery.status())) add(order, NotificationType.DELIVERY_DELIVERED, "Votre commande #" + orderId + " est livree.");
        }
        return repository.findByOrderIdOrderByIdDesc(orderId);
    }
    private void add(OrderDto order, NotificationType type, String message) {
        if (repository.existsByOrderIdAndType(order.id(), type)) return;
        try {
            repository.saveAndFlush(new Notification(order.id(), order.customerId(), type, message));
        } catch (DataIntegrityViolationException e) {
            if (!repository.existsByOrderIdAndType(order.id(), type)) throw e;
        }
    }
    public Notification markRead(Long id) {
        Notification n = repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification introuvable"));
        n.markRead();
        return repository.save(n);
    }
}