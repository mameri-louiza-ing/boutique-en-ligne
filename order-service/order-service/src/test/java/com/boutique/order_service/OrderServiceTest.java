package com.boutique.order_service;

import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private OrderRepository repo;
    private CustomerClient customerClient;
    private ProductClient productClient;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        repo = mock(OrderRepository.class);
        customerClient = mock(CustomerClient.class);
        productClient = mock(ProductClient.class);

        orderService = new OrderService(
                repo, customerClient, productClient);
    }

    private void clientValide() {
        when(customerClient.getCustomer(1L))
                .thenReturn(new CustomerDto(
                        1L, "Sara", "Test", "sara@test.com"));
    }

    private void produitValide(int stock) {
        when(productClient.getProduct(2L))
                .thenReturn(new ProductDto(
                        2L, "Souris", 2000.0, stock));
    }

    // TEST 1 : Commande valide
    @Test
    void commandeValide() {
        clientValide();
        produitValide(10);

        when(repo.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order resultat = orderService.createOrder(
                new OrderRequest(1L, 2L, 3));

        assertEquals("CONFIRMED", resultat.getStatus());
        assertEquals(6000.0, resultat.getTotalPrice(), 0.001);
        assertEquals(3, resultat.getQuantity());

        verify(productClient).decreaseStock(2L, 3);
        verify(repo).save(any(Order.class));
    }

    // TEST 2 : Client inexistant
    @Test
    void clientInexistant() {
        FeignException.NotFound erreur =
                mock(FeignException.NotFound.class);

        when(customerClient.getCustomer(1L))
                .thenThrow(erreur);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(
                        new OrderRequest(1L, 2L, 1)));

        assertEquals(404, exception.getStatusCode().value());
        verify(repo, never()).save(any(Order.class));
        verifyNoInteractions(productClient);
    }

    // TEST 3 : Produit inexistant
    @Test
    void produitInexistant() {
        clientValide();

        FeignException.NotFound erreur =
                mock(FeignException.NotFound.class);

        when(productClient.getProduct(2L))
                .thenThrow(erreur);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(
                        new OrderRequest(1L, 2L, 1)));

        assertEquals(404, exception.getStatusCode().value());
        verify(repo, never()).save(any(Order.class));
        verify(productClient, never())
                .decreaseStock(anyLong(), anyInt());
    }

    // TEST 4 : Stock insuffisant
    @Test
    void stockInsuffisant() {
        clientValide();
        produitValide(2);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(
                        new OrderRequest(1L, 2L, 5)));

        assertEquals(409, exception.getStatusCode().value());

        verify(repo, never()).save(any(Order.class));
        verify(productClient, never())
                .decreaseStock(anyLong(), anyInt());
    }

    // TEST 5 : Echec de diminution du stock
    @Test
    void echecMiseAJourStock() {
        clientValide();
        produitValide(10);

        doThrow(new RuntimeException("Erreur de stock"))
                .when(productClient).decreaseStock(2L, 3);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(
                        new OrderRequest(1L, 2L, 3)));

        assertEquals(409, exception.getStatusCode().value());
        verify(repo, never()).save(any(Order.class));
    }

    // TEST 6 : Service indisponible
    @Test
    void serviceIndisponible() {
        when(customerClient.getCustomer(1L))
                .thenThrow(new RuntimeException("Service indisponible"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(
                        new OrderRequest(1L, 2L, 1)));

        assertEquals(503, exception.getStatusCode().value());
        verify(repo, never()).save(any(Order.class));
    }

    // TEST 7 : Compensation du stock
    @Test
    void compensationStock() {
        clientValide();
        produitValide(10);

        when(repo.save(any(Order.class)))
                .thenThrow(new RuntimeException("Erreur MySQL"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(
                        new OrderRequest(1L, 2L, 3)));

        assertEquals(500, exception.getStatusCode().value());

        verify(productClient).decreaseStock(2L, 3);
        verify(productClient).increaseStock(2L, 3);
    }

    // TEST 8 : Quantite invalide
    @Test
    void quantiteInvalide() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(
                        new OrderRequest(1L, 2L, 0)));

        assertEquals(400, exception.getStatusCode().value());

        verifyNoInteractions(repo, customerClient, productClient);
    }
}