package com.raphael.billingmanager.domains.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Table(name = "client_tb")
@Entity
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column
    private String companyName;

    @Column
    private String name;

    @Column
    private String email;

    @Column
    private String password;

    @Column
    private String mercadoPagoAccessToken;

    @Column
    private String webhookSecret;

    @Column
    private String n8nKey;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tab_user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role_id")
    private List<String> roles = new ArrayList<>();
}
