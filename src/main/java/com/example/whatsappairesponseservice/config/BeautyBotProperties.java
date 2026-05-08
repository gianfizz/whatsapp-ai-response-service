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
    private BotCapabilitiesConfig botCapabilities = new BotCapabilitiesConfig();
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
    public static class BotCapabilitiesConfig {
        private boolean canCollectLeadData = true;
        private boolean canNotifyHuman = true;
        private boolean canConfirmAppointment = false;
        private boolean canCheckAvailability = false;
        private boolean canGiveExactPrices = false;
        private boolean canProvideMedicalAdvice = false;
        private boolean canCancelAppointments = false;
        private boolean canRescheduleAppointments = false;
    }

    @Data
    public static class Ai {
        /**
         * Habilita llamadas a OpenAI. El uso concreto se controla con decision.enabled.
         */
        private boolean enabled = false;

        private Decision decision = new Decision();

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
         * Timeout para llamadas a IA.
         */
        private int timeoutSeconds = 12;

        @Data
        public static class Decision {
            /**
             * Si esta en true, OpenAI decide estado, datos y respuesta.
             */
            private boolean enabled = false;

            /**
             * Si falla OpenAI, usa el flujo rule-based local.
             */
            private boolean fallbackEnabled = true;
        }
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
         * App Secret de Meta para validar la firma X-Hub-Signature-256 del webhook.
         */
        private String appSecret;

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
