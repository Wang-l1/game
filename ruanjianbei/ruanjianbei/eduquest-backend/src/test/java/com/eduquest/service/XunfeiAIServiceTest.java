package com.eduquest.service;

import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class XunfeiAIServiceTest {

    @Test
    public void testSignatureGeneration() {
        String apiKey = "77d9f8f231b1c600e71ff404f74a0ef7";
        String apiSecret = "ODZmZGYyYmMyYTFmYzdkODY4ZTllYWQ0";
        String host = "xingchen-api.xf-yun.com";
        String date = "Mon, 08 Jun 2026 09:00:00 GMT";
        String requestLine = "POST /workflow/v1/chat/completions HTTP/1.1";

        String signatureOrigin = String.format("host: %s\ndate: %s\n%s", host, date, requestLine);
        System.out.println("=== Signature Origin ===");
        System.out.println(signatureOrigin);

        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] signatureBytes = mac.doFinal(signatureOrigin.getBytes(StandardCharsets.UTF_8));
            String signature = Base64.getEncoder().encodeToString(signatureBytes);

            System.out.println("\n=== Generated Signature ===");
            System.out.println(signature);

            String authorization = String.format("api_key=\"%s\", algorithm=\"hmac-sha256\", headers=\"host date request-line\", signature=\"%s\"", apiKey, signature);
            System.out.println("\n=== Authorization before Base64 ===");
            System.out.println(authorization);

            String finalAuth = Base64.getEncoder().encodeToString(authorization.getBytes(StandardCharsets.UTF_8));
            System.out.println("\n=== Final Authorization Header ===");
            System.out.println(finalAuth);
            System.out.println("Length: " + finalAuth.length());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}