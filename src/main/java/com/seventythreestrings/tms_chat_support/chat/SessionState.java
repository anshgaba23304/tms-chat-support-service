package com.seventythreestrings.tms_chat_support.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionState {

    private List<ConversationMessage> messages = new ArrayList<>();

    /**
     * When we asked "Shall I onboard this org?" this holds the orgId we're waiting for yes/no on.
     * Null when not in that state.
     */
    private String pendingOnboardOrgId;

    public static SessionState create() {
        return new SessionState(new ArrayList<>(), null);
    }
}
