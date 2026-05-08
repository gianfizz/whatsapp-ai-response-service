package com.example.whatsappairesponseservice.application;

import com.example.whatsappairesponseservice.conversation.model.ChatMessage;
import com.example.whatsappairesponseservice.conversation.model.ChatResult;

public interface ChatService {

    ChatResult handleMessage(ChatMessage request);
}


