package com.example.whatsappairesponseservice.service;

import com.example.whatsappairesponseservice.model.ChatMessage;
import com.example.whatsappairesponseservice.model.ChatResult;

public interface ChatService {

    ChatResult handleMessage(ChatMessage request);
}
