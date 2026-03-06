package com.raphael.billingmanager.controllers;

import com.raphael.billingmanager.domains.models.Invoice;
import com.raphael.billingmanager.dtos.InvoiceRequest;
import com.raphael.billingmanager.services.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/invoices")
@Tag(name = "Invoices", description = "Operations related to invoice management")
public class InvoiceController {

    @Value("${n8n.service.token}")
    private String n8nKey;

    @Autowired
    private InvoiceService service;

    @Operation(
            summary = "Create a new invoice",
            description = "Creates a new invoice and generates a Pix payment code"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Invoice created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    @PostMapping
    public ResponseEntity<Invoice> createInvoice(@RequestBody InvoiceRequest request, String id) {
        Invoice createdInvoice = service.createInvoice(request, id);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdInvoice);
    }


    @Operation(
            summary = "Mark invoices as notified",
            description = "Marks a list of invoices as notified after sending payment reminders"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoices updated successfully")
    })
    @PatchMapping
    public ResponseEntity<List<Invoice>> notifyInvoices(@RequestBody List<Invoice> invoices, @RequestHeader(value = "X-System-Token",
            required = false) String token){
        if(!n8nKey.equals(token)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(service.markInvoicesAsNotified(invoices));
    }

    @Operation(
            summary = "Renew an expired invoice",
            description = "Creates a new invoice based on an expired one and generates a new Pix code"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoice renewed successfully"),
            @ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    @PostMapping("/renew")
    public ResponseEntity<Invoice> renewInvoice(@RequestBody Invoice expiredInvoice, @RequestHeader(value = "X-System-Token",
            required = false)
    String token) {
        if(!n8nKey.equals(token)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(service.renewInvoice(expiredInvoice));
    }

    @Operation(
            summary = "Receive payment webhook",
            description = "Endpoint called by external systems (n8n or Mercado Pago) to confirm invoice payment"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment processed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid payload")
    })
    @PostMapping("/payment")
    public ResponseEntity<String> receivePaymentNotification(@RequestBody Map<String, Long> payload) {
        Long invoiceId = payload.get("invoiceId");
        service.confirmPaymentWebhook(invoiceId);
        return ResponseEntity.ok("Payment successfully processed via webhook!");
    }

    @Operation(
            summary = "Get expired invoices",
            description = "Returns all invoices that are expired and still pending notification"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of expired invoices returned")
    })

    @GetMapping("/expired")
    public ResponseEntity<List<Invoice>> findExpiredInvoices(@RequestHeader(value = "X-System-Token", required = false)
                                                                 String token) {
        if(!n8nKey.equals(token)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        List<Invoice> expiredInvoices = service.findExpiredInvoices();
        return ResponseEntity.ok(expiredInvoices);
    }


}
