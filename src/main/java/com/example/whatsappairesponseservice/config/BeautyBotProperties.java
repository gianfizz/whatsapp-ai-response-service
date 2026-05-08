package com.example.whatsappairesponseservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "beauty-bot")
public class BeautyBotProperties {

    private String clinicName;
    private String location;
    private String openingHours;
    private boolean advisorNotificationEnabled;
    /**
     * Propiedad legacy.
     * Si se informa y no hay overrides por estado, se usa para todos los estados reutilizables.
     */
    private Integer conversationSessionReuseHours;
    private Conversation conversation = new Conversation();
    private Ai ai = new Ai();
    private Whatsapp whatsapp = new Whatsapp();

    @Data
    public static class Conversation {
        /**
         * Ventana de reutilizacion para COLLECTING_DATA.
         */
        private Integer collectingReuseHours;

        /**
         * Ventana de reutilizacion para READY_FOR_HUMAN.
         */
        private Integer readyForHumanReuseHours;

        /**
         * Ventana de reutilizacion para HUMAN_HANDOFF.
         */
        private Integer humanHandoffReuseHours;
    }

    @Data
    public static class Ai {
        /**
         * Si esta en false, se usa solo el texto base del backend.
         * Si esta en true, se usa OpenAI para redactar la respuesta final
         * manteniendo la decision de negocio del backend.
         */
        private boolean enabled = false;

        /**
         * Base URL compatible con OpenAI Responses API.
         */
        private String baseUrl = "https://api.openai.com/v1";

        /**
         * API key. Recomendado: cargar desde variable de entorno OPENAI_API_KEY.
         */
        private String apiKey;

        /**
         * Modelo usado para redactar la respuesta final.
         */
        private String model = "gpt-5.4-mini";

        /**
         * Timeout para llamadas de redaccion a IA.
         */
        private int timeoutSeconds = 12;
    }

    @Data
    public static class Whatsapp {
        /**
         * Habilita el adaptador de webhook + envio a WhatsApp Cloud API.
         */
        private boolean enabled = false;

        /**
         * Token para la verificacion del webhook (hub.verify_token).
         */
        private String verifyToken;

        /**
         * Token de acceso del numero de WhatsApp Cloud API.
         */
        private String accessToken;

        /**
         * Phone Number ID de Meta usado para enviar mensajes.
         */
        private String phoneNumberId;

        /**
         * Base URL del Graph API incluyendo version.
         * Ejemplo: https://graph.facebook.com/v22.0
         */
        private String baseUrl = "https://graph.facebook.com/v22.0";
    }
}


