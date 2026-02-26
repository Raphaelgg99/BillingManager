package com.raphael.billingmanager.controllers;

import com.raphael.billingmanager.services.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhook")
public class WebhookController {

    @Autowired
    private InvoiceService invoiceService;

    @PostMapping
    public ResponseEntity<Void> handleNotification(
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) String id,
            @RequestParam(name = "data.id", required = false) String dataId, // Pega o formato Webhook
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String clientId) {

        System.out.println("\n========================================");
        System.out.println("🔔 WEBHOOK RECEBIDO DO MERCADO PAGO!");
        System.out.println("Topic: " + topic);
        System.out.println("Type: " + type);
        System.out.println("ID (IPN): " + id);
        System.out.println("Data.ID (Webhook): " + dataId);
        System.out.println("Client ID: " + clientId);
        System.out.println("========================================\n");

        String idPagamento = id != null ? id : dataId;

        if (clientId != null && idPagamento != null) {
            if ("payment".equals(topic) || "payment".equals(type)) {
                invoiceService.processPaymentNotification(idPagamento, clientId);
            }
        } else {
            System.out.println("⚠️ Webhook ignorado: Faltou clientId ou ID do Pagamento.");
        }

        return ResponseEntity.ok().build();
    }
}
