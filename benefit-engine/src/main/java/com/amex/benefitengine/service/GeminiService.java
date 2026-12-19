package com.amex.benefitengine.service;

import com.amex.benefitengine.model.BenefitRule;
import com.amex.benefitengine.model.Transaction;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiService {

    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key:}")
    private String apiKey;

    // Configurable via GEMINI_MODEL so retired models can be upgraded without code changes.
    @Value("${gemini.model:gemini-2.5-flash}")
    private String geminiModel;

    private static final String GEMINI_API_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public GeminiResponse generateJustificationAndDraft(Transaction tx, BenefitRule rule) {
        if (apiKey == null || apiKey.isBlank()) {
            log.info("GEMINI_API_KEY is not configured; using deterministic fallback for rule {}", rule.getId());
            return defaultResponse(tx, rule);
        }

        String prompt = String.format(
                "You are an automated claims assistant for a credit card company. " +
                "A customer made a purchase of $%.2f at %s on %s. " +
                "This purchase qualifies for '%s' in category '%s' (min $%.2f, within %d days). " +
                "Return raw JSON (no markdown fences) with string fields 'justificationText' and 'claimDraft'. " +
                "Include only verified facts and leave [Describe what happened to the item here] in 'claimDraft'.",
                tx.getAmount(), tx.getMerchantName(), tx.getTransactionDate(),
                rule.getBenefitType(), rule.getTargetCategory(), rule.getMinAmount(), rule.getMaxDaysSinceTransaction()
        );

        try {
            // Serialize request with Jackson so quotes/newlines in merchant names cannot break JSON.
            String requestBody = objectMapper.writeValueAsString(
                    Map.of("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))))
            );
            String activeModel = (geminiModel == null || geminiModel.isBlank()) ? "gemini-2.5-flash" : geminiModel.trim();
            String apiUrl = GEMINI_API_BASE_URL + activeModel + ":generateContent";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + "?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(15))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return parseGeminiJson(extractTextFromGeminiResponse(response.body()), tx, rule);
            }
            log.error("Gemini API returned HTTP {}", response.statusCode());
            return defaultResponse(tx, rule);
        } catch (Exception e) {
            log.error("Failed to call Gemini API", e);
            return defaultResponse(tx, rule);
        }
    }

    private String extractTextFromGeminiResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (textNode.isMissingNode() || !textNode.isTextual()) {
            return "{}";
        }
        String trimmed = textNode.asText().trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline > -1) trimmed = trimmed.substring(firstNewline + 1);
            int closingFence = trimmed.lastIndexOf("```");
            if (closingFence > -1) trimmed = trimmed.substring(0, closingFence);
        }
        return trimmed.trim();
    }

    private GeminiResponse parseGeminiJson(String json, Transaction tx, BenefitRule rule) {
        GeminiResponse fallback = defaultResponse(tx, rule);
        try {
            JsonNode node = objectMapper.readTree(json);
            String justification = node.path("justificationText").asText("").trim();
            String draft = node.path("claimDraft").asText("").trim();
            GeminiResponse result = new GeminiResponse();
            result.setJustificationText(justification.isEmpty() ? fallback.getJustificationText() : justification);
            result.setClaimDraft(draft.isEmpty() ? fallback.getClaimDraft() : draft);
            return result;
        } catch (Exception e) {
            log.warn("Error parsing Gemini JSON payload; using fallback response", e);
            return fallback;
        }
    }

    private GeminiResponse defaultResponse(Transaction tx, BenefitRule rule) {
        GeminiResponse res = new GeminiResponse();
        res.setJustificationText(String.format(
                "Your $%.2f purchase at %s qualifies for %s (%s category, minimum $%.2f within %d days).",
                tx.getAmount(), tx.getMerchantName(), rule.getBenefitType(),
                rule.getTargetCategory(), rule.getMinAmount(), rule.getMaxDaysSinceTransaction()
        ));
        res.setClaimDraft(String.format(
                "I am filing a %s claim for my purchase at %s on %s in the amount of $%.2f.\n\n[Describe what happened to the item here]",
                rule.getBenefitType(), tx.getMerchantName(), tx.getTransactionDate(), tx.getAmount()
        ));
        return res;
    }

    public static class GeminiResponse {
        private String justificationText;
        private String claimDraft;
        public String getJustificationText() { return justificationText; }
        public void setJustificationText(String justificationText) { this.justificationText = justificationText; }
        public String getClaimDraft() { return claimDraft; }
        public void setClaimDraft(String claimDraft) { this.claimDraft = claimDraft; }
    }
}