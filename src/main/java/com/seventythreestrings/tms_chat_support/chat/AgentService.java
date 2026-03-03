package com.seventythreestrings.tms_chat_support.chat;

import com.seventythreestrings.tms_chat_support.onboarding.OnboardingCheckService;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class AgentService {

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"
    );
    private static final String EXTRACT_ORG_ID_SYSTEM =
            "You extract organization IDs from user messages. Reply with ONLY the organization ID (UUID or alphanumeric identifier) if you can find one. If no org ID is present, reply with exactly: NONE. No other text.";

    private final ConversationStore conversationStore;
    private final OnboardingCheckService onboardingCheckService;
    private final ChatModel chatModel;

    public AgentService(ConversationStore conversationStore,
                        OnboardingCheckService onboardingCheckService,
                        ChatModel chatModel) {
        this.conversationStore = conversationStore;
        this.onboardingCheckService = onboardingCheckService;
        this.chatModel = chatModel;
    }

    public ChatResponse chat(String sessionId, String message) {
        if (sessionId == null || sessionId.isBlank()) {
            return ChatResponse.builder()
                    .answer("Please provide a sessionId to continue the conversation.")
                    .build();
        }
        String trimmedMessage = message != null ? message.trim() : "";
        if (trimmedMessage.isEmpty()) {
            return ChatResponse.builder()
                    .answer("Please send a message.")
                    .build();
        }

        SessionState state = conversationStore.getOrCreate(sessionId);

        // Already asked "Shall I onboard?" — interpret yes/no
        if (state.getPendingOnboardOrgId() != null) {
            String answer = handleYesNo(state.getPendingOnboardOrgId(), trimmedMessage);
            state.setPendingOnboardOrgId(null);
            appendAndSave(state, sessionId, trimmedMessage, answer);
            return ChatResponse.builder().answer(answer).build();
        }

        // User said "no" or "yes" but we have no pending question (e.g. different session) — give ending remarks / hint
        if (isLikelyYesOrNo(trimmedMessage)) {
            String answer = "I don't have a pending onboarding question in this session. Please use the same session ID for all messages in our conversation, then say 'yes' or 'no'. You can start with: Is org <uuid> onboarded?";
            appendAndSave(state, sessionId, trimmedMessage, answer);
            return ChatResponse.builder().answer(answer).build();
        }

        // Extract org id from message (UUID regex first, then LLM)
        String orgId = extractOrgId(trimmedMessage);
        if (orgId == null || orgId.isBlank() || "NONE".equalsIgnoreCase(orgId)) {
            String answer = "Please provide an organization ID so I can check if it is onboarded. You can include it in your message (e.g. 'Is org b10d0b32-e50b-41ff-80cb-8b5b0adb474a onboarded?').";
            appendAndSave(state, sessionId, trimmedMessage, answer);
            return ChatResponse.builder().answer(answer).build();
        }

        boolean onboarded = onboardingCheckService.isOnboarded(orgId);
        if (onboarded) {
            String answer = "Organization " + orgId + " is onboarded (it has transaction types configured).";
            appendAndSave(state, sessionId, trimmedMessage, answer);
            return ChatResponse.builder().answer(answer).build();
        }

        // Not onboarded — ask shall I onboard and store pending
        state.setPendingOnboardOrgId(orgId);
        String answer = "Organization " + orgId + " is not onboarded. Would you like me to onboard this org? (yes/no)";
        appendAndSave(state, sessionId, trimmedMessage, answer);
        return ChatResponse.builder().answer(answer).build();
    }

    private String handleYesNo(String orgId, String userMessage) {
        String lower = userMessage.toLowerCase().trim();
        // Check "no" first — end conversation with closing remarks
        if (lower.matches("no|n|don't|dont|cancel|nevermind|never mind|end")) {
            return "Understood. No onboarding was performed. If you need anything else, start a new question with an org ID. Goodbye.";
        }
        if (lower.matches("yes|y|onboard|please do|sure|ok|okay|do it|go ahead")) {
            return performOnboardStub(orgId);
        }
        return "Please answer yes or no: would you like me to onboard this org?";
    }

    /** Stub: returns a message only. Replace with real onboarding API call when ready. */
    private String performOnboardStub(String orgId) {
        return "Organization " + orgId + " has been onboarded.";
    }

    private boolean isLikelyYesOrNo(String message) {
        if (message == null) return false;
        String lower = message.toLowerCase().trim();
        return lower.matches("no|n|yes|y|don't|dont|cancel|end|ok|okay");
    }

    private String extractOrgId(String message) {
        var matcher = UUID_PATTERN.matcher(message);
        if (matcher.find()) {
            return matcher.group();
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

    private void appendAndSave(SessionState state, String sessionId, String userContent, String assistantContent) {
        List<ConversationMessage> messages = state.getMessages();
        messages.add(new ConversationMessage(ConversationMessage.Role.USER, userContent));
        messages.add(new ConversationMessage(ConversationMessage.Role.ASSISTANT, assistantContent));
        conversationStore.save(sessionId, state);
    }
}
