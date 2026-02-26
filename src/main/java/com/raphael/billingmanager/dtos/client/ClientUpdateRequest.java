package com.raphael.billingmanager.dtos.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientUpdateRequest(
        String companyName,

        String name,

        @Email(message = "E-mail inválido")
        String email,

        @Size(min = 6, message = "Senha deve ter no mínimo 6 caracteres")
        String password,

        String mercadoPagoAccessToken,

        String webhookSecret
) {}

