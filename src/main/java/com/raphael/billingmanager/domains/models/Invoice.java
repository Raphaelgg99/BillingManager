package com.raphael.billingmanager.domains.models;

import com.raphael.billingmanager.domains.enums.InvoiceStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Getter
@Setter
@Table(name = "invoice_tb")
@Entity
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private String buyerName;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @Column
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private String email;

    @Column
    private boolean notified = false;

    @Column
    private Integer notificationCount = 0;

    @Column
    private OffsetDateTime expirationDate;

    @Column(length = 500) // Pix copy-and-paste code is quite long
    private String pixCode;

}
