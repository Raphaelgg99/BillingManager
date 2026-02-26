package com.raphael.billingmanager.controllers;

import com.raphael.billingmanager.dtos.Login;
import com.raphael.billingmanager.dtos.Sessao;
import com.raphael.billingmanager.services.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/login")
public class LoginController {

    private final LoginService loginService;

    @PostMapping
    public ResponseEntity<Sessao> logar(@RequestBody Login login){
        return ResponseEntity.ok(loginService.logar(login));
    }
}
