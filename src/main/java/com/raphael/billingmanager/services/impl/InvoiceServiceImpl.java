package com.raphael.billingmanager.services.impl;

import com.raphael.billingmanager.domains.enums.InvoiceStatus;
import com.raphael.billingmanager.domains.models.Client;
import com.raphael.billingmanager.domains.models.Invoice;
import com.raphael.billingmanager.dtos.InvoiceRequest;
import com.raphael.billingmanager.repository.ClientRepository;
import com.raphael.billingmanager.repository.InvoiceRepository;
import com.raphael.billingmanager.services.InvoiceService;
import com.raphael.billingmanager.services.MercadoPagoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    @Autowired
    private MercadoPagoService service;

    @Autowired
    private InvoiceRepository repository;

    @Autowired
    private ClientRepository clientRepository;


    @Override
    public Invoice createInvoice(InvoiceRequest invoiceRequest, String id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        String usuarioLogado = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!client.getEmail().equals(usuarioLogado)) {
            throw new AccessDeniedException("Operação negada: Você não tem permissão para deletar esta conta.");
        }

        if (client.getMercadoPagoAccessToken() == null || client.getMercadoPagoAccessToken().isBlank()) {
            throw new IllegalStateException("⚠️ A empresa ainda não configurou o Mercado Pago! Acesse o painel para configurar.");
        }
        Invoice newInvoice = new Invoice();
        newInvoice.setDescription(invoiceRequest.description()); // Product/Service
        newInvoice.setAmount(invoiceRequest.amount());
        newInvoice.setBuyerName(invoiceRequest.buyerName());
        newInvoice.setStatus(InvoiceStatus.PENDING);
        newInvoice.setCreatedAt(LocalDateTime.now());
        newInvoice.setExpirationDate(OffsetDateTime.now().plusMinutes(15));
        newInvoice.setEmail(invoiceRequest.email());
        newInvoice.setClient(client);
        newInvoice = repository.save(newInvoice);
        String pixCopyPasteCode = service.generatePix(
                newInvoice.getAmount(),
                newInvoice.getDescription(),
                client.getMercadoPagoAccessToken(),
                newInvoice.getId(),
                client.getId()
        );

        newInvoice.setPixCode(pixCopyPasteCode);

        return repository.save(newInvoice);
    }

    @Override
    public Invoice confirmPaymentWebhook(Long invoiceId) {
        Invoice invoice = repository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            return invoice;
        }

        invoice.setStatus(InvoiceStatus.PAID);
        Invoice savedInvoice = repository.save(invoice);

        // 2. AQUI ENTRA O N8N QUE FALTAVA
        try {
            // Coloque a URL do seu Workflow do n8n aqui
            String n8nWebhookUrl = "http://localhost:5678/webhook/mercado-pago";

            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> payload = new HashMap<>();
            payload.put("email", invoice.getEmail());
            payload.put("nomeComprador", invoice.getBuyerName());
            payload.put("valor", invoice.getAmount());
            payload.put("descricao", invoice.getDescription());
            payload.put("emailVendedor", invoice.getClient().getEmail());
            payload.put("nomeVendedor", invoice.getClient().getName());
            payload.put("status", "PAGO");

            restTemplate.postForLocation(n8nWebhookUrl, payload);
        } catch (Exception e) {
            // Loga o erro, mas não para o processo (o dinheiro já caiu, o banco já atualizou)
            System.err.println("Erro ao chamar n8n: " + e.getMessage());
        }

        return savedInvoice;
    }

    @Override
    public void processPaymentNotification(String idPagamentoMp, String clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        String tokenDoCliente = client.getMercadoPagoAccessToken();

        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://api.mercadopago.com/v1/payments/" + idPagamentoMp;

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + tokenDoCliente);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            Map<String, Object> body = response.getBody();

            if (body != null && "approved".equals(body.get("status"))) {
                String idFaturaStr = (String) body.get("external_reference");
                if (idFaturaStr != null) {
                    Long idFatura = Long.valueOf(idFaturaStr);
                    confirmPaymentWebhook(idFatura); // Chama seu método que já existe
                }
            }
        } catch (Exception e) {
            System.out.println("\n❌ ERRO FATAL AO VALIDAR PAGAMENTO: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public List<Invoice> findExpiredInvoices(String id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
        String usuarioLogado = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!client.getEmail().equals(usuarioLogado)) {
            throw new AccessDeniedException("Operação negada: Você não tem permissão para deletar esta conta.");
        }

        List<Invoice> expiredInvoices = repository.findByClient(client);
        expiredInvoices.removeIf(invoice -> invoice.getNotificationCount() > 3);

        return expiredInvoices;
    }

    @Override
    public List<Invoice> markInvoicesAsNotified(List<Invoice> invoices) {
        List<Invoice> notifiedInvoices = new ArrayList<>();
        for (Invoice invoice : invoices) {
            invoice.setNotified(true);
            notifiedInvoices.add(invoice);
        }
        repository.saveAll(notifiedInvoices);

        return notifiedInvoices;
    }

    @Override
    @Scheduled(fixedRate = 60000)
    public void processExpiredInvoices() {
        OffsetDateTime now = OffsetDateTime.now();
        List<Invoice> overdueInvoices =
                repository.findByStatusAndExpirationDateBefore(
                        InvoiceStatus.PENDING,
                        now
                );
        if (!overdueInvoices.isEmpty()) {
            for (Invoice invoice : overdueInvoices) {
                invoice.setStatus(InvoiceStatus.EXPIRED);
            }
            repository.saveAll(overdueInvoices);
            System.out.println("⏰ Scheduler: "
                    + overdueInvoices.size()
                    + " invoice(s) status updated to EXPIRED");

        }
    }


    @Override
    public Invoice renewInvoice(Invoice expiredInvoice) {
        Invoice newInvoice = new Invoice();
        newInvoice = repository.save(newInvoice);
        newInvoice.setBuyerName(expiredInvoice.getBuyerName());
        newInvoice.setEmail(expiredInvoice.getEmail());
        newInvoice.setDescription(expiredInvoice.getDescription());
        newInvoice.setAmount(expiredInvoice.getAmount());
        newInvoice.setStatus(InvoiceStatus.PENDING);
        newInvoice.setClient(expiredInvoice.getClient());
        newInvoice.setCreatedAt(LocalDateTime.now());
        newInvoice.setExpirationDate(OffsetDateTime.now().plusMinutes(2));
        newInvoice.setNotificationCount(
                expiredInvoice.getNotificationCount() + 1
        );

        String pixCopyPasteCode = service.generatePix(
                newInvoice.getAmount(),
                newInvoice.getDescription(),
                expiredInvoice.getClient().getMercadoPagoAccessToken(),
                newInvoice.getId(),
                expiredInvoice.getClient().getId()
        );

        newInvoice.setPixCode(pixCopyPasteCode);

        repository.save(newInvoice);

        return newInvoice;
    }

    @Override
    @Scheduled(fixedDelay = 300000) // Roda a cada 5 minutos
    public void checkPendingPayments() {
        System.out.println("🔄 Iniciando varredura de faturas pendentes (Cinto e Suspensório)...");

        List<Invoice> faturasPendentes = repository.findByStatus(InvoiceStatus.PENDING);

        if (faturasPendentes.isEmpty()) {
            return;
        }

        for (Invoice invoice : faturasPendentes) {
            String tokenDoCliente = invoice.getClient().getMercadoPagoAccessToken();

            boolean estaPago = service.isPaymentApproved(invoice.getId(), tokenDoCliente);

            if (estaPago) {
                System.out.println("✅ RECUPERADO NA VARREDURA! Fatura ID " + invoice.getId() + " estava paga.");

                confirmPaymentWebhook(invoice.getId());
            }
        }
    }
}
