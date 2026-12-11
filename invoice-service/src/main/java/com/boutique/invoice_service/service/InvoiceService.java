package com.boutique.invoice_service.service;
import com.boutique.invoice_service.client.*;
import com.boutique.invoice_service.dto.*;
import com.boutique.invoice_service.entity.Invoice;
import com.boutique.invoice_service.repository.InvoiceRepository;
import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.function.Supplier;
@Service
public class InvoiceService {
    private final InvoiceRepository repository;
    private final OrderClient orders;
    private final PaymentClient payments;
    private final CustomerClient customers;
    private final ProductClient products;
    public InvoiceService(InvoiceRepository repository, OrderClient orders, PaymentClient payments,
                          CustomerClient customers, ProductClient products) {
        this.repository = repository; this.orders = orders; this.payments = payments;
        this.customers = customers; this.products = products;
    }
    public List<Invoice> getAll() { return repository.findAll(); }
    public Invoice getById(Long id) {
        return repository.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Facture introuvable"));
    }
    public Invoice create(InvoiceRequest request) {
        if (request.orderId() == null || request.orderId() <= 0)
            throw error(HttpStatus.BAD_REQUEST, "Commande obligatoire");
        Long id = request.orderId();
        if (repository.existsByOrderId(id)) throw error(HttpStatus.CONFLICT, "Facture deja existante");
        OrderDto order = remote(orders::getOrders, "Order-service", HttpStatus.NOT_FOUND).stream()
                .filter(o -> id.equals(o.id())).findFirst()
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Commande introuvable"));
        if (!"CONFIRMED".equals(order.status()) || order.totalPrice() == null || order.totalPrice().signum() <= 0
                || order.customerId() == null || order.productId() == null || order.quantity() == null || order.quantity() <= 0)
            throw error(HttpStatus.CONFLICT, "Commande non facturable");
        PaymentDto payment = remote(() -> payments.getPayment(id), "Payment-service", HttpStatus.CONFLICT);
        BigDecimal amount = order.totalPrice().setScale(2, RoundingMode.HALF_UP);
        if (payment == null || !id.equals(payment.orderId()) || !"PAID".equals(payment.status())
                || !"DZD".equals(payment.currency()) || payment.amount() == null || amount.compareTo(payment.amount()) != 0)
            throw error(HttpStatus.CONFLICT, "Paiement non valide pour cette commande");
        CustomerDto customer = remote(() -> customers.getCustomer(order.customerId()), "Customer-service", HttpStatus.NOT_FOUND);
        ProductDto product = remote(() -> products.getProduct(order.productId()), "Product-service", HttpStatus.NOT_FOUND);
        if (customer == null || !order.customerId().equals(customer.id()) || product == null || !order.productId().equals(product.id()))
            throw error(HttpStatus.CONFLICT, "References incoherentes");
        String name = (safe(customer.firstName()) + " " + safe(customer.lastName())).trim();
        String item = safe(product.name()).trim();
        if (name.isBlank()) name = "Client #" + customer.id();
        if (item.isBlank()) item = "Produit #" + product.id();
        try {
            return repository.saveAndFlush(new Invoice(id, customer.id(), limit(name), product.id(), limit(item), order.quantity(), amount));
        } catch (DataIntegrityViolationException e) {
            throw error(HttpStatus.CONFLICT, "Conflit lors de la creation de facture");
        }
    }
    private static String safe(String s) { return s == null ? "" : s; }
    private static String limit(String s) { return s.substring(0, Math.min(512, s.length())); }
    private static ResponseStatusException error(HttpStatus status, String message) { return new ResponseStatusException(status, message); }
    private static <T> T remote(Supplier<T> call, String name, HttpStatus notFound) {
        try { return call.get(); }
        catch (FeignException e) {
            if (e.status() == 404) throw error(notFound, "Donnee introuvable dans " + name);
            throw error(HttpStatus.SERVICE_UNAVAILABLE, name + " indisponible");
        }
    }
}