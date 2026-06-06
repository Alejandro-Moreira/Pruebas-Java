package com.prueba.pruebajava.ParteC;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.HttpInteractionBuilder;
import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "PaymentService")
class PaymentClientContractTest {

    @Pact(consumer = "OrderService")
    public V4Pact createPact(PactBuilder builder) {
        return builder
            .given("El sistema de pagos está operativo")
            .expectsToReceiveHttpInteraction("Una solicitud para autorizar un pago", (HttpInteractionBuilder http) -> http
                .withRequest(request -> request
                    .method("POST")
                    .path("/payments/authorize")
                    .headers(Map.of("Content-Type", "application/json"))
                    .body("{\"accountId\":\"12345\",\"amount\":100.0}")
                )
                .willRespondWith(response -> response
                    .status(200)
                    .headers(Map.of("Content-Type", "application/json"))
                    .body("{\"status\":\"AUTHORIZED\"}")
                )
            )
            .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "createPact")
    void testAuthorizePayment_GeneratesContract(MockServer mockServer) {
        RestTemplate restTemplate = new RestTemplate();
        PaymentClient client = new PaymentClient(restTemplate, mockServer.getUrl());

        boolean isAuthorized = client.authorize("12345", 100.0);

        assertTrue(isAuthorized);
    }
}
