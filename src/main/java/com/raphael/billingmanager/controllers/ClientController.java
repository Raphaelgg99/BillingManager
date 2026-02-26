package com.raphael.billingmanager.controllers;

import com.raphael.billingmanager.dtos.client.ClientRequest;
import com.raphael.billingmanager.dtos.client.ClientResponse;
import com.raphael.billingmanager.dtos.client.ClientUpdateRequest;
import com.raphael.billingmanager.services.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService service;

    // 1. POST - Criar Conta (Público - Geralmente)
    @PostMapping
    public ResponseEntity<ClientResponse> create(@RequestBody @Valid ClientRequest request) {
        ClientResponse response = service.createClient(request);

        // Boas práticas REST: Retornar Header 'Location' com a URL do novo recurso
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    // 2. GET - Buscar por ID (Protegido - Próprio usuário ou Admin)
    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(service.getClientById(id));
    }

    // 3. GET - Listar Todos (Protegido - Apenas Admin)
    @GetMapping
    public ResponseEntity<List<ClientResponse>> findAll() {
        return ResponseEntity.ok(service.findAllClients());
    }

    // 4. PUT - Atualizar Dados e Configurar Integração (Protegido)
    @PutMapping("/{id}")
    public ResponseEntity<ClientResponse> update(@PathVariable String id, @RequestBody @Valid ClientUpdateRequest request) {
        return ResponseEntity.ok(service.updateClient(id, request));
    }

    // 5. DELETE - Cancelar Conta (Protegido - Admin ou Próprio usuário)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.deleteClient(id);
        // Retorna 204 No Content (Padrão para deleção com sucesso)
        return ResponseEntity.noContent().build();
    }
}
