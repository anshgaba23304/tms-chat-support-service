package com.seventythreestrings.tms_chat_support.onboarding;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatOnboardingRequest {

    /**
     * Natural language question, e.g. "Is this org onboarded?" or "Is org 550e8400-e29b-41d4-a716-446655440000 onboarded?"
     */
    private String message;

    /**
     * Optional. If provided, this org ID is used for the onboarding check. Otherwise the AI will try to extract it from the message.
     */
    private String orgId;
}
