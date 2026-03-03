package com.seventythreestrings.tms_chat_support.chat;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store for session-based conversation state.
 * Key: sessionId (from client). Value: SessionState (messages + optional pendingOnboardOrgId).
 * Data is lost on JVM restart.
 */
@Component
public class ConversationStore {

    private final Map<String, SessionState> sessions = new ConcurrentHashMap<>();

    public SessionState getOrCreate(String sessionId) {
        return sessions.computeIfAbsent(sessionId, k -> SessionState.create());
    }

    public void save(String sessionId, SessionState state) {
        sessions.put(sessionId, state);
    }
}
