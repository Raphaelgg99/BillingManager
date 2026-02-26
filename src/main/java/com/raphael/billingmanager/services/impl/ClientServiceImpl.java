package com.raphael.billingmanager.services.impl;

import com.raphael.billingmanager.domains.models.Client;
import com.raphael.billingmanager.dtos.client.ClientRequest;
import com.raphael.billingmanager.dtos.client.ClientResponse;
import com.raphael.billingmanager.dtos.client.ClientUpdateRequest;
import com.raphael.billingmanager.repository.ClientRepository;
import com.raphael.billingmanager.services.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository repository;

    private final BCryptPasswordEncoder encoder;

    @Override
    public ClientResponse createClient(ClientRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        }
        Client newClient = new Client();
        newClient.setCompanyName(request.companyName());
        newClient.setName(request.name());
        newClient.setEmail(request.email());
        newClient.setPassword(encoder.encode(request.password()));
        newClient.setRoles(Collections.singletonList("USER"));

        // 3. Tratamento dos Campos Opcionais (Tokens)
        // Se o usuário já mandou no cadastro, a gente salva. Se não, fica null.
        if (request.mercadoPagoAccessToken() != null && !request.mercadoPagoAccessToken().isBlank()) {
            newClient.setMercadoPagoAccessToken(request.mercadoPagoAccessToken());
        }

        if (request.webhookSecret() != null && !request.webhookSecret().isBlank()) {
            newClient.setWebhookSecret(request.webhookSecret());
        }

        Client savedClient = repository.save(newClient);

        return new ClientResponse(
                savedClient.getId(),
                savedClient.getCompanyName(),
                savedClient.getName(),
                savedClient.getEmail()
        );
    }

    @Override
    public ClientResponse getClientById(String id) {
        Client client = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com ID: " + id));

        String usuarioLogado = SecurityContextHolder.getContext().getAuthentication().getName();

        System.out.println("=== DEBUG GET ID ===");
        System.out.println("Email do Banco: [" + client.getEmail() + "]");
        System.out.println("Email do Token: [" + usuarioLogado + "]");
        System.out.println("Iguais? " + client.getEmail().equals(usuarioLogado));

        if (!client.getEmail().equals(usuarioLogado)) {
            throw new AccessDeniedException("Operação negada: Você não tem permissão para deletar esta conta.");
        }

        return new ClientResponse(
                client.getId(),
                client.getCompanyName(),
                client.getName(),
                client.getEmail()
        );
    }

    @Override
    public List<ClientResponse> findAllClients() {
        return repository.findAll()
                .stream()
                .map(client -> new ClientResponse(
                        client.getId(),
                        client.getCompanyName(),
                        client.getName(),
                        client.getEmail()
                ))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional // Importante para garantir consistência no Update
    public ClientResponse updateClient(String id, ClientUpdateRequest request) {
        Client client = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        String usuarioLogado = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!client.getEmail().equals(usuarioLogado)) {
            throw new AccessDeniedException("Operação negada: Você não tem permissão para deletar esta conta.");
        }

        if (request.companyName() != null) {
            client.setCompanyName(request.companyName());
        }

        if (request.name() != null) {
            client.setName(request.companyName());
        }

        if (request.email() != null && !request.email().isBlank()) {
            // Só reclama se o email existe E não é o email atual deste cliente
            if (!client.getEmail().equals(request.email()) && repository.existsByEmail(request.email())) {
                throw new IllegalArgumentException("Este e-mail já está em uso por outro cliente.");
            }
            client.setEmail(request.email());
        }

        if (request.password() != null && !request.password().isBlank()) {
            client.setPassword(encoder.encode(request.password()));
        }

        if (request.mercadoPagoAccessToken() != null && !request.mercadoPagoAccessToken().isBlank()) {
            client.setMercadoPagoAccessToken(request.mercadoPagoAccessToken());
        }

        if (request.webhookSecret() != null && !request.webhookSecret().isBlank()) {
            client.setWebhookSecret(request.webhookSecret());
        }

        Client saved = repository.save(client);

        return new ClientResponse(
                saved.getId(),
                saved.getCompanyName(),
                saved.getName(),
                saved.getEmail()
        );
    }

    @Override
    public void deleteClient(String id) {
        Client client = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        String usuarioLogado = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!client.getEmail().equals(usuarioLogado)) {
            throw new AccessDeniedException("Operação negada: Você não tem permissão para deletar esta conta.");
        }
        repository.delete(client);
    }
}
