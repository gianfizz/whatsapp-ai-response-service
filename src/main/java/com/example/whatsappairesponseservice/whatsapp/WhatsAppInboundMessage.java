package com.example.whatsappairesponseservice.whatsapp;

public record WhatsAppInboundMessage(String messageId, String fromPhone, String textBody) {
}
