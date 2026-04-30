package com.location.event.controller;

import com.location.event.service.ChatbotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ChatbotController {

    private final ChatbotService chatbotService;

    @PostMapping("/chat")
    @ResponseBody
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request, HttpSession session) {
        
        @SuppressWarnings("unchecked")
        List<ChatMessage> conversation = (List<ChatMessage>) session.getAttribute("chatHistory");
        if (conversation == null) {
            conversation = new ArrayList<>();
        }
        
        conversation.add(new ChatMessage("user", request.getMessage()));
        
        String response = chatbotService.getResponseWithHistory(request.getMessage(), conversation);
        
        conversation.add(new ChatMessage("bot", response));
        
        if (conversation.size() > 20) {
            conversation = conversation.subList(conversation.size() - 20, conversation.size());
        }
        
        session.setAttribute("chatHistory", conversation);
        
        return ResponseEntity.ok(new ChatResponse(response, conversation));
    }
    
    @GetMapping("/chat/history")
    @ResponseBody
    public ResponseEntity<List<ChatMessage>> getHistory(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<ChatMessage> conversation = (List<ChatMessage>) session.getAttribute("chatHistory");
        return ResponseEntity.ok(conversation != null ? conversation : new ArrayList<>());
    }
    
    @PostMapping("/chat/clear")
    @ResponseBody
    public ResponseEntity<Void> clearHistory(HttpSession session) {
        session.removeAttribute("chatHistory");
        return ResponseEntity.ok().build();
    }
    
    public static class ChatRequest {
        private String message;
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
    
    public static class ChatResponse {
        private String response;
        private List<ChatMessage> history;
        
        public ChatResponse(String response, List<ChatMessage> history) {
            this.response = response;
            this.history = history;
        }
        
        public String getResponse() { return response; }
        public List<ChatMessage> getHistory() { return history; }
    }
    
    public static class ChatMessage {
        private String role;
        private String content;
        
        public ChatMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }
        
        public String getRole() { return role; }
        public String getContent() { return content; }
    }
}