package com.raphael.billingmanager.repository;

import com.raphael.billingmanager.domains.enums.InvoiceStatus;
import com.raphael.billingmanager.domains.models.Client;
import com.raphael.billingmanager.domains.models.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByStatusAndNotified(InvoiceStatus status, boolean notified);
    List<Invoice> findByStatusAndExpirationDateBefore(InvoiceStatus status, OffsetDateTime currentDate);
    List<Invoice> findByClient(Client client);
    List<Invoice> findByStatus(InvoiceStatus status);
}
