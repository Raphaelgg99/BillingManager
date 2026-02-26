package com.raphael.billingmanager.services.impl;

import com.raphael.billingmanager.services.MercadoPagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MercadoPagoServiceImpl implements MercadoPagoService {


    @Override
    public String generatePix(Double amount, String description, String accessToken, Long idFatura, String idClient) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://api.mercadopago.com/v1/payments";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.set("X-Idempotency-Key", UUID.randomUUID().toString());
        headers.set("Content-Type", "application/json");

        Map<String, Object> body = new HashMap<>();
        body.put("transaction_amount", amount);
        body.put("description", description);
        body.put("payment_method_id", "pix");

        body.put("external_reference", String.valueOf(idFatura));

        // --- A MUDANÇA ESTÁ AQUI ---
        // 1. Coloque seu endereço do Ngrok ATUAL aqui (sem a barra no final)
        String meuNgrok = "https://overofficiously-bloomed-cary.ngrok-free.dev";

        // 2. Montamos a URL passando o idClient como parâmetro
        String urlNotificacao = meuNgrok + "/api/webhook?clientId=" + idClient;

        body.put("notification_url", urlNotificacao);

        Map<String, String> payer = new HashMap<>();
        payer.put("email", "cliente@email.com"); // Pode deixar genérico ou pegar do Client
        body.put("payer", payer);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);

            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null && responseBody.containsKey("point_of_interaction")) {
                Map<String, Object> poi = (Map<String, Object>) responseBody.get("point_of_interaction");
                Map<String, Object> transactionData = (Map<String, Object>) poi.get("transaction_data");

                return (String) transactionData.get("qr_code");
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 3. REMOVI O RETORNO FALSO
            // Se der erro, tem que estourar erro! Se retornar aquele código estático,
            // o cliente vai tentar pagar e vai dar erro no banco dele.
            throw new RuntimeException("Erro ao criar PIX no Mercado Pago: " + e.getMessage());
        }

        return null;
    }

    @Override
    public boolean isPaymentApproved(Long idFatura, String accessToken) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = "https://api.mercadopago.com/v1/payments/search?external_reference=" + idFatura;

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + accessToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            Map<String, Object> body = response.getBody();

            if (body != null && body.containsKey("results")) {
                List<Map<String, Object>> resultados = (List<Map<String, Object>>) body.get("results");
                for (Map<String, Object> pagamento : resultados) {
                    if ("approved".equals(pagamento.get("status"))) {
                        return true; // Achou um pagamento aprovado!
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao consultar MP para a fatura " + idFatura + ": " + e.getMessage());
        }
        return false;
    }


}
