package com.example.demoo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class DemooApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(DemooApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // 1. Step: Generate Webhook
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> body = new HashMap<>();
        body.put("name", "Naveen Raj");
        body.put("regNo", "0105CS221117");
        body.put("email", "navinku9090@gmail.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                generateUrl,
                HttpMethod.POST,
                request,
                Map.class
        );

        System.out.println("Webhook Response: " + response.getBody());

        String webhookUrl = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        // 2. Step: Solve SQL Question (apne regNo ke last 2 digit ke hisab se Question 1 ya 2 solve karo)
        String finalQuery = "SELECT * FROM table_name;"; // TODO: Apna SQL Query daalna

        // 3. Step: Submit Final Query
        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken); // JWT token

        Map<String, String> answerBody = new HashMap<>();
        answerBody.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> answerRequest = new HttpEntity<>(answerBody, headers);

        ResponseEntity<String> finalResponse = restTemplate.exchange(
                webhookUrl,
                HttpMethod.POST,
                answerRequest,
                String.class
        );

        System.out.println("Final Submission Response: " + finalResponse.getBody());
    }
}