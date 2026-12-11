package com.boutique.delivery_service.service;

import com.boutique.delivery_service.client.OrderClient;
import com.boutique.delivery_service.dto.*;
import com.boutique.delivery_service.entity.*;
import com.boutique.delivery_service.repository.DeliveryRepository;
import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class DeliveryService {
    private final DeliveryRepository repository;
    private final OrderClient orderClient;

    public DeliveryService(DeliveryRepository repository, OrderClient orderClient) {
        this.repository = repository;
        this.orderClient = orderClient;
    }
    public List<Delivery> getAll() { return repository.findAll(); }
    public Delivery getById(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Livraison introuvable"));
    }
    public Delivery create(DeliveryRequest request) {
        if (request.orderId() == null || request.orderId() <= 0 ||
            request.address() == null || request.address().isBlank() || request.address().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Commande et adresse valides obligatoires");
        }
        if (repository.existsByOrderId(request.orderId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une livraison existe deja pour cette commande");
        }
        List<OrderDto> orders;
        try {
            orders = orderClient.getOrders();
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Order-service indisponible", e);
        }
        if (orders == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Reponse Order-service invalide");
        }
        OrderDto order = orders.stream().filter(o -> request.orderId().equals(o.id())).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
        if (!"CONFIRMED".equals(order.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La commande doit etre confirmee");
        }
        try {
            return repository.saveAndFlush(new Delivery(request.orderId(), request.address().trim()));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflit lors de la creation de la livraison", e);
        }
    }
    public Delivery updateStatus(Long id, DeliveryStatus newStatus) {
        if (newStatus == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut obligatoire");
        }
        Delivery delivery = getById(id);
        DeliveryStatus current = delivery.getStatus();
        boolean valid = current == newStatus ||
            (current == DeliveryStatus.PREPARING && newStatus == DeliveryStatus.SHIPPED) ||
            (current == DeliveryStatus.SHIPPED && newStatus == DeliveryStatus.DELIVERED);
        if (!valid) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Transition de statut invalide");
        }
        delivery.setStatus(newStatus);
        try {
            return repository.saveAndFlush(delivery);
        } catch (OptimisticLockingFailureException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Livraison modifiee simultanement", e);
        }
    }
}