package com.raphael.billingmanager.services;

import com.raphael.billingmanager.domains.models.Client;
import com.raphael.billingmanager.dtos.client.ClientRequest;
import com.raphael.billingmanager.dtos.client.ClientResponse;
import com.raphael.billingmanager.dtos.client.ClientUpdateRequest;

import java.util.List;

public interface ClientService {

    ClientResponse createClient(ClientRequest request);

    ClientResponse getClientById(String id);

    List<ClientResponse> findAllClients();

    ClientResponse updateClient(String id, ClientUpdateRequest request);

    void deleteClient(String id);
}
