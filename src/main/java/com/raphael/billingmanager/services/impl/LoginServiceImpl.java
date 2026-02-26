package com.raphael.billingmanager.services.impl;

import com.raphael.billingmanager.config.JWTCreator;
import com.raphael.billingmanager.config.JWTObject;
import com.raphael.billingmanager.config.SecurityConfig;
import com.raphael.billingmanager.domains.models.Client;
import com.raphael.billingmanager.dtos.Login;
import com.raphael.billingmanager.dtos.Sessao;
import com.raphael.billingmanager.repository.ClientRepository;
import com.raphael.billingmanager.services.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {

    private final ClientRepository repository;

    private final BCryptPasswordEncoder encoder;

    private final JWTCreator jwtCreator;

    private final SecurityConfig securityConfig;

    @Override
    @Transactional(readOnly = true)
    public Sessao logar(Login login) {
        Client client = repository.findByEmail(login.email())
                .orElseThrow(() -> new RuntimeException("Credenciais inválidas"));

        boolean passwordOk = encoder.matches(login.password(), client.getPassword());
        if (!passwordOk) {
            throw new RuntimeException("Credenciais inválidas");
        }
        System.out.println("Roles associadas ao usuário: " + client.getRoles());

        JWTObject jwtObject = new JWTObject();
        jwtObject.setIssuedAt(new Date(System.currentTimeMillis()));
        jwtObject.setExpiration(new Date(System.currentTimeMillis() + securityConfig.getEXPIRATION()));
        jwtObject.setRoles(client.getRoles());
        jwtObject.setSubject(client.getEmail());

        String token = jwtCreator.gerarToken(jwtObject);

        return new Sessao(client.getEmail(), token);
    }

}
