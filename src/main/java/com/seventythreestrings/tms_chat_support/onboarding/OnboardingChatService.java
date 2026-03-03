package com.seventythreestrings.tms_chat_support.onboarding;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

@Service
public class OnboardingChatService {

    private static final String EXTRACT_ORG_ID_SYSTEM =
            "You extract organization IDs from user messages. Reply with ONLY the organization ID (UUID or alphanumeric identifier) if you can find one. If no org ID is present, reply with exactly: NONE. No other text.";

    private static final String FORMAT_ANSWER_SYSTEM =
            "You are a helpful assistant. Reply in one short sentence. Be clear and professional.";

    private final ChatModel chatModel;
    private final OnboardingCheckService onboardingCheckService;

    public OnboardingChatService(ChatModel chatModel, OnboardingCheckService onboardingCheckService) {
        this.chatModel = chatModel;
        this.onboardingCheckService = onboardingCheckService;
    }

    public ChatOnboardingResponse handleOnboardingQuestion(String message, String suppliedOrgId) {
        String orgId = suppliedOrgId;
        if (orgId == null || orgId.isBlank()) {
            orgId = extractOrgIdFromMessage(message);
        } else {
            orgId = orgId.trim();
        }

        if (orgId == null || orgId.isBlank() || "NONE".equalsIgnoreCase(orgId)) {
            return ChatOnboardingResponse.builder()
                    .answer("Please provide an organization ID so I can check if it is onboarded. You can include it in your message or pass it as orgId.")
                    .orgId(null)
                    .onboarded(false)
                    .build();
        }

        boolean onboarded = onboardingCheckService.isOnboarded(orgId);
        String answer = formatAnswer(orgId, onboarded, message);
        return ChatOnboardingResponse.builder()
                .answer(answer)
                .orgId(orgId)
                .onboarded(onboarded)
                    .build();
    }

    private String extractOrgIdFromMessage(String message) {
        if (message == null || message.isBlank()) {
            return "NONE";
        }
        String prompt = EXTRACT_ORG_ID_SYSTEM + "\n\nUser message: " + message;
        String reply = chatModel.call(new Prompt(new UserMessage(prompt)))
                .getResult()
                .getOutput()
                .getText();
        if (reply != null) {
            reply = reply.trim();
        }
        return (reply == null || reply.isEmpty()) ? "NONE" : reply;
    }

    private String formatAnswer(String orgId, boolean onboarded, String userMessage) {
        String fact = onboarded
                ? "Organization " + orgId + " is onboarded (it has transaction types configured)."
                : "Organization " + orgId + " is not onboarded (no transaction types found).";
        String prompt = FORMAT_ANSWER_SYSTEM + "\n\nFact to convey: " + fact + "\n\nUser asked: " + userMessage + "\n\nReply in one short sentence.";
        return chatModel.call(new Prompt(new UserMessage(prompt)))
                .getResult()
                .getOutput()
                .getText();
    }
}
