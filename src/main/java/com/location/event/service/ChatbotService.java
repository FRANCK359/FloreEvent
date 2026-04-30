package com.location.event.service;

import com.location.event.controller.ChatbotController;

import java.util.List;

public interface ChatbotService {
    String getResponse(String message);
    String getResponseWithHistory(String message, List<ChatbotController.ChatMessage> history);
}