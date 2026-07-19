package com.amex.benefitengine.service;

import com.amex.benefitengine.model.BenefitRule;
import com.amex.benefitengine.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
@Slf4j
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";

    public GeminiResponse generateJustificationAndDraft(Transaction tx, BenefitRule rule) {
        String prompt = String.format(
            "You are an automated claims assistant for a credit card company. " +
            "A customer made a purchase of $%.2f at %s on %s. " +
            "This purchase qualifies for the '%s' benefit because it is in the '%s' category and meets the criteria (min $%.2f, within %d days). " +
            "Generate a JSON response with exactly two fields: 'justificationText' (a friendly, 1-2 sentence explanation to the user about why this transaction qualifies) and 'claimDraft'. " +
            "For 'claimDraft', generate a short, formal paragraph that pre-fills a claim form. It must ONLY contain verified facts (merchant, date, amount, applicable policy). Do NOT invent or assert that the item was damaged or lost. Instead, leave a clear placeholder bracketed like [Describe what happened to the item here] so the user can fill it in. " +
            "Do not include any markdown formatting like ```json in the output, return just the raw JSON object.",
            tx.getAmount(), tx.getMerchantName(), tx.getTransactionDate().toString(),
            rule.getBenefitType(), rule.getTargetCategory(), rule.getMinAmount(), rule.getMaxDaysSinceTransaction()
        );

        String requestBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + prompt.replace("\"", "\\\"").replace("\n", " ") + "\"}]}]}";

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GEMINI_API_URL + "?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Extremely simple manual parsing for hackathon speed without importing Jackson manually
                String body = response.body();
                String contentText = extractTextFromGeminiResponse(body);
                
                // ContentText should be a JSON string like {"justificationText": "...", "claimDraft": "..."}
                return parseGeminiJson(contentText);
            } else {
                log.error("Gemini API Error: {} - {}", response.statusCode(), response.body());
                return defaultResponse(rule);
            }

        } catch (Exception e) {
            log.error("Failed to call Gemini API", e);
            return defaultResponse(rule);
        }
    }

    private String extractTextFromGeminiResponse(String responseBody) {
        // Very basic extraction of the text part from Gemini response
        // In production, use Jackson Object Mapper
        try {
            int textIndex = responseBody.indexOf("\"text\": \"");
            if (textIndex > -1) {
                int start = textIndex + 9;
                int end = responseBody.indexOf("\"", start);
                // Unescape newlines and quotes
                String text = responseBody.substring(start, end)
                        .replace("\\n", "")
                        .replace("\\\"", "\"");
                return text;
            }
        } catch (Exception e) {
            log.warn("Error parsing Gemini raw response");
        }
        return "{}";
    }

    private GeminiResponse parseGeminiJson(String json) {
        GeminiResponse result = new GeminiResponse();
        try {
            // Very naive JSON parsing for the hackathon MVP
            int justStart = json.indexOf("\"justificationText\":") + 20;
            int justEnd = json.indexOf("\",", justStart);
            if (justEnd > -1) {
                result.setJustificationText(json.substring(justStart, justEnd).replace("\"", "").trim());
            }

            int draftStart = json.indexOf("\"claimDraft\":") + 13;
            int draftEnd = json.lastIndexOf("\"");
            if (draftEnd > -1) {
                result.setClaimDraft(json.substring(draftStart, draftEnd).replace("\"", "").trim());
            }
        } catch (Exception e) {
            log.warn("Error parsing Gemini JSON object");
        }
        
        if (result.getJustificationText() == null) result.setJustificationText("Candidate for: Purchase Protection");
        if (result.getClaimDraft() == null) result.setClaimDraft("I am filing a claim under my Purchase Protection benefit...");
        
        return result;
    }

    private GeminiResponse defaultResponse(BenefitRule rule) {
        GeminiResponse res = new GeminiResponse();
        res.setJustificationText("Candidate for: " + rule.getBenefitType() + " (LLM unavailable)");
        res.setClaimDraft("Please provide details for your " + rule.getBenefitType() + " claim.");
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
