package com.boutique.invoice_service.controller;

import com.boutique.invoice_service.dto.InvoiceRequest;
import com.boutique.invoice_service.entity.Invoice;
import com.boutique.invoice_service.service.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @GetMapping
    public List<Invoice> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Invoice getById(@PathVariable("id") Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Invoice create(@RequestBody InvoiceRequest request) {
        return service.create(request);
    }

    @GetMapping(value = "/{id}/pdf",
            produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@PathVariable("id") Long id) {

        Invoice invoice = service.getById(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"facture-"
                                + invoice.getNumber() + ".pdf\"")
                .body(InvoicePdf.render(invoice));
    }
}