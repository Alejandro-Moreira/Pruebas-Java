package com.prueba.pruebajava.ParteC;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

// DTOs
record PaymentRequest(String accountId, Double amount) {}
record PaymentResponse(String status) {}

public class PaymentClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PaymentClient(RestTemplate restTemplate, String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public boolean authorize(String accountId, Double amount) {
        PaymentRequest request = new PaymentRequest(accountId, amount);
        String url = baseUrl + "/payments/authorize";
        
        ResponseEntity<PaymentResponse> response = restTemplate.postForEntity(
                url, request, PaymentResponse.class
        );
        
        return response.getStatusCode().is2xxSuccessful() && 
               "AUTHORIZED".equals(response.getBody().status());
    }
}