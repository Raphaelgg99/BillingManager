package com.raphael.billingmanager.services;

import com.raphael.billingmanager.dtos.Login;
import com.raphael.billingmanager.dtos.Sessao;

public interface LoginService {

    Sessao logar(Login login);
}
