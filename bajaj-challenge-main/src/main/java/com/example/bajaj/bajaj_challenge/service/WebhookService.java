package com.example.bajaj.bajaj_challenge.service;

import com.example.bajaj.bajaj_challenge.dto.WebhookRequest;
import com.example.bajaj.bajaj_challenge.dto.WebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void startProcess() {
        try {
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            WebhookRequest request = new WebhookRequest(
                    "Rachit Kumar",
                    "22BCE2991",
                    "kashyaprachit027@gmail.com");

            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                    url,
                    request,
                    WebhookResponse.class);

            WebhookResponse webhookResponse = response.getBody();
            if (webhookResponse == null) {
                System.out.println("❌ Failed to generate webhook!");
                return;
            }

            System.out.println("✅ Webhook generated: " + webhookResponse.getWebhook());
            System.out.println("✅ Access Token: " + webhookResponse.getAccessToken());

            submitSolution(webhookResponse.getWebhook(), webhookResponse.getAccessToken());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void submitSolution(String webhookUrl, String accessToken) {
        String finalQuery = "SELECT d.DEPARTMENT_NAME, " +
                "MAX(p.AMOUNT) AS SALARY, " +
                "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, " +
                "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE " +
                "FROM EMPLOYEE e " +
                "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                "WHERE DAY(p.PAYMENT_TIME) != 1 " +
                "GROUP BY d.DEPARTMENT_NAME, e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, e.DOB " +
                "HAVING MAX(p.AMOUNT) = ( " +
                "    SELECT MAX(p2.AMOUNT) " +
                "    FROM PAYMENTS p2 " +
                "    JOIN EMPLOYEE e2 ON p2.EMP_ID = e2.EMP_ID " +
                "    WHERE e2.DEPARTMENT = d.DEPARTMENT_ID " +
                "    AND DAY(p2.PAYMENT_TIME) != 1 " +
                "    GROUP BY e2.EMP_ID " +
                "    ORDER BY MAX(p2.AMOUNT) DESC " +
                "    LIMIT 1 " +
                ") " +
                "ORDER BY d.DEPARTMENT_NAME;";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 🔑 Exactly as per requirement
        headers.set("Authorization", accessToken);

        Map<String, String> body = new HashMap<>();
        body.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> result = restTemplate.postForEntity(webhookUrl, entity, String.class);
            System.out.println("✅ Response: " + result.getStatusCode());
            System.out.println("✅ Body: " + result.getBody());
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            System.err.println("❌ Error: " + e.getStatusCode());
            System.err.println("❌ Response Body: " + e.getResponseBodyAsString());
            System.err.println("❌ Headers: " + e.getResponseHeaders());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
