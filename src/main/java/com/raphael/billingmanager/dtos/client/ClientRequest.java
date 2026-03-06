package com.raphael.billingmanager.dtos.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank(message = "O nome da empresa é obrigatório")
        String companyName,

        @NotBlank(message = "O nome da cliente é obrigatório")
        String name,

        @NotBlank
        @Email(message = "E-mail inválido")
        String email,

        @NotBlank(message = "Favor colocar uma senha")
        @Size(min = 6, message = "Senha deve ter no mínimo 6 caracteres")
        String password,

        @Size(min = 10, message = "A chave do n8n deve ter no mínimo 10 caracteres")
        String n8nKey,

        String mercadoPagoAccessToken,

        String webhookSecret
) {}

