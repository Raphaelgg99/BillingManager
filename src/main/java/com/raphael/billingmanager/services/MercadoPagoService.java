package com.raphael.billingmanager.services;

public interface MercadoPagoService {
    String generatePix(Double valor, String descricao, String accessToken, Long idFatura, String idClient);
    boolean isPaymentApproved(Long idFatura, String accessToken);
}
