package com.raphael.billingmanager.services;

import com.raphael.billingmanager.domains.models.Invoice;
import com.raphael.billingmanager.dtos.InvoiceRequest;

import java.util.List;

public interface InvoiceService {

    Invoice createInvoice(InvoiceRequest invoiceRequest, String id);

    Invoice confirmPaymentWebhook(Long invoiceId);

    void processPaymentNotification(String idPagamentoMp, String clientId);

    List<Invoice> findExpiredInvoices(String id);

    List<Invoice> markInvoicesAsNotified(List<Invoice> invoices);

    void processExpiredInvoices();

    Invoice renewInvoice(Invoice expiredInvoice);

    void checkPendingPayments();
}
