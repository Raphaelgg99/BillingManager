package com.raphael.billingmanager.repository;

import com.raphael.billingmanager.domains.models.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, String > {
    boolean existsByEmail(String email);
    Optional<Client> findByEmail(String email);
    Optional<Client> findByIdAndN8nKey(String id, String n8nKey);
}
