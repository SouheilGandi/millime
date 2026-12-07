package com.proxy.pay.utils;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Component
public class ChifcoClient {

    @Value("${chifco.api.base-url}")
    private String baseUrl;

    @Value("${chifco.api.email}")
    private String email;

    @Value("${chifco.api.password}")
    private String password;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private String authToken;

    public ChifcoClient() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    private synchronized void authenticate() {
        String url = baseUrl + "/enduser/authentif";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> body = Map.of(
                "mail", email,
                "password", password,
                "user_role", "Distributor"
        );
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);
        ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, request, JsonNode.class);
        if (response.getStatusCode().is2xxSuccessful() && response.getBody().get("ResponseCode").asInt() == 0) {
            authToken = response.getHeaders().getFirst("authorization");
            log.info("Authenticated with Chifco.");
        } else {
            throw new RuntimeException("Chifco authentication failed");
        }
    }

    private HttpHeaders createAuthHeaders() {
        authenticate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("authorization", authToken);
        return headers;
    }

    public JsonNode topUpSale(String phoneNumber, String operator, BigDecimal amount) {
        String url = baseUrl + "/TopUpSale";
        HttpHeaders headers = createAuthHeaders();
        Map<String, Object> body = Map.of(
                "idDist", email,
                "DistPassword", password,
                "phoneNumber", phoneNumber,
                "consommation", 1,
                "amount", amount,
                "idOp", operator
        );
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, request, JsonNode.class);
        if (response.getStatusCode().is2xxSuccessful()) {
            return response.getBody();
        } else {
            throw new RuntimeException("Chifco TopUpSale failed: " + response.getStatusCode());
        }
    }

    public JsonNode buyRechargeCode(String phoneNumber, String operator, BigDecimal amount, Integer numberOfVouchers) {
        String url = baseUrl + "/BuyRechargeCode";
        HttpHeaders headers = createAuthHeaders();
        Map<String, Object> body = Map.of(
                "IdDist", email,
                "DistPassword", password,
                "PhoneNumber", phoneNumber,
                "IdOp", operator,
                "AmountOfRecharges", amount,
                "NumberOfVouchers", numberOfVouchers
        );
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.POST, request, JsonNode.class);
        if (response.getStatusCode().is2xxSuccessful()) {
            return response.getBody();
        } else {
            throw new RuntimeException("Chifco BuyRechargeCode failed: " + response.getStatusCode());
        }
    }
}