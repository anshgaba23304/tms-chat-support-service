package com.seventythreestrings.tms_chat_support.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationMessage {

    public enum Role {
        USER,
        ASSISTANT
    }

    private Role role;
    private String content;
}
