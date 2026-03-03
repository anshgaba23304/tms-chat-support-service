package com.seventythreestrings.tms_chat_support.chat;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final AgentService agentService;

    public ChatController(AgentService agentService) {
        this.agentService = agentService;
    }

    /**
     * Session-based chat. Send the same sessionId for the whole conversation.
     * When the assistant asks "Would you like me to onboard this org?", reply "yes" or "no"
     * in the next message with the same sessionId.
     */
    @PostMapping(value = "/chat", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        String sessionId = request.getSessionId();
        String message = request.getMessage() != null ? request.getMessage() : "";
        ChatResponse response = agentService.chat(sessionId, message);
        return ResponseEntity.ok(response);
    }
}
