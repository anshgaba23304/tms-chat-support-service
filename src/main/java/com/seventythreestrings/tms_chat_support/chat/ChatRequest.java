package com.seventythreestrings.tms_chat_support.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    /** Client-generated session id; same value for the whole conversation. */
    private String sessionId;

    /** User message for this turn. */
    private String message;
}
