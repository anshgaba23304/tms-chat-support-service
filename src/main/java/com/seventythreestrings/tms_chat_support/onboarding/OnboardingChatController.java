package com.seventythreestrings.tms_chat_support.onboarding;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class OnboardingChatController {

    private final OnboardingChatService onboardingChatService;
    private final OnboardingCheckService onboardingCheckService;

    public OnboardingChatController(OnboardingChatService onboardingChatService,
                                    OnboardingCheckService onboardingCheckService) {
        this.onboardingChatService = onboardingChatService;
        this.onboardingCheckService = onboardingCheckService;
    }

    /**
     * Direct check: is this org onboarded? (No AI required.)
     * Onboarding = at least one record in tx_transaction_types for that org_id.
     */
    @GetMapping(value = "/onboarding/check", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> checkOnboarding(@RequestParam String orgId) {
        boolean onboarded = onboardingCheckService.isOnboarded(orgId);
        return ResponseEntity.ok(Map.of(
                "orgId", orgId,
                "onboarded", onboarded
        ));
    }

    /**
     * Ask in natural language whether an organization is onboarded.
     * Pass org ID in the body or include it in the message; the AI will try to extract it.
     * Onboarding = at least one record in tx_transaction_types for that org_id.
     */
    @PostMapping(value = "/chat/onboarding", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ChatOnboardingResponse> askOnboarding(@RequestBody ChatOnboardingRequest request) {
        String message = request.getMessage() != null ? request.getMessage() : "";
        String orgId = request.getOrgId();
        ChatOnboardingResponse response = onboardingChatService.handleOnboardingQuestion(message, orgId);
        return ResponseEntity.ok(response);
    }
}
