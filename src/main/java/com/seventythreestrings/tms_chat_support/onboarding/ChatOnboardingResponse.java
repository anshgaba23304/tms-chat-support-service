package com.seventythreestrings.tms_chat_support.onboarding;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatOnboardingResponse {

    /** Natural language answer for the user. */
    private String answer;

    /** Org ID that was checked (from request or extracted from message). */
    private String orgId;

    /** Whether the org is onboarded (has at least one record in tx_transaction_types). */
    private boolean onboarded;
}
