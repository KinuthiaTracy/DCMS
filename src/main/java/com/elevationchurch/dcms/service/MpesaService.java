package com.elevationchurch.dcms.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class MpesaService {

    // These pull your secret keys straight from application.properties!
    @Value("${mpesa.consumer-key}")
    private String consumerKey;

    @Value("${mpesa.consumer-secret}")
    private String consumerSecret;

    @Value("${mpesa.passkey}")
    private String passkey;

    @Value("${mpesa.shortcode}")
    private String shortcode;

    @Value("${mpesa.callback-url}")
    private String callbackUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    // 1. Get the VIP Access Token from Safaricom
    public String getAccessToken() {
        String url = "https://sandbox.safaricom.co.ke/oauth/v1/generate?grant_type=client_credentials";

        // Combine Key and Secret, then Base64 encode them
        String authString = consumerKey + ":" + consumerSecret;
        String encodedAuth = Base64.getEncoder().encodeToString(authString.getBytes(StandardCharsets.UTF_8));

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Basic " + encodedAuth);

        HttpEntity<String> request = new HttpEntity<>(headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);
            return response.getBody().get("access_token").toString();
        } catch (Exception e) {
            System.out.println("ERROR GETTING MPESA TOKEN: " + e.getMessage());
            return null;
        }
    }

    // 2. Trigger the STK Push (PIN Pop-up) on the user's phone
    public String sendStkPush(String phoneNumber, String amount, String reference) {
        String token = getAccessToken();
        if (token == null) return "{\"message\": \"Failed to connect to Safaricom.\"}";

        String url = "https://sandbox.safaricom.co.ke/mpesa/stkpush/v1/processrequest";

        // Generate the exact timestamp Safaricom demands (YYYYMMDDHHMMSS)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);

        // Encrypt the password: Base64(Shortcode + Passkey + Timestamp)
        String passwordStr = shortcode + passkey + timestamp;
        String password = Base64.getEncoder().encodeToString(passwordStr.getBytes(StandardCharsets.UTF_8));

        // Format phone number to start with 254
        if (phoneNumber.startsWith("0")) {
            phoneNumber = "254" + phoneNumber.substring(1);
        } else if (phoneNumber.startsWith("+")) {
            phoneNumber = phoneNumber.substring(1);
        }

        // Build the massive JSON payload Safaricom expects
        Map<String, Object> payload = new HashMap<>();
        payload.put("BusinessShortCode", shortcode);
        payload.put("Password", password);
        payload.put("Timestamp", timestamp);
        payload.put("TransactionType", "CustomerPayBillOnline");
        payload.put("Amount", amount);
        payload.put("PartyA", phoneNumber);
        payload.put("PartyB", shortcode);
        payload.put("PhoneNumber", phoneNumber);
        payload.put("CallBackURL", callbackUrl); // Where Safaricom sends the receipt!
        payload.put("AccountReference", reference);
        payload.put("TransactionDesc", "Elevation Church Donation");

        // Attach the VIP Token
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            System.out.println("SAFARICOM RESPONSE: " + response.getBody());
            return response.getBody();
        } catch (Exception e) {
            System.out.println("STK PUSH ERROR: " + e.getMessage());
            return "{\"message\": \"Error triggering M-Pesa.\"}";
        }
    }
}