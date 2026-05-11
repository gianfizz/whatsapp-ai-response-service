package com.example.whatsappairesponseservice.ai.openai;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.conversation.state.RequiredField;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.model.MessageAnalysis;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OpenAiReplyRequestFactory {

    private final BeautyBotProperties properties;

    public Map<String, Object> build(
            ConversationSession session,
            MessageAnalysis analysis,
            BotDecision decision,
            RequiredField missingField,
            String model
    ) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("model", model);
        request.put("store", false);
        request.put("temperature", 0.35);
        request.put("instructions", buildInstructions());
        request.put("input", List.of(Map.of(
                "role", "user",
                "content", buildUserInput(session, analysis, decision, missingField)
        )));
        return request;
    }

    private String buildInstructions() {
        return String.join("\n",
                "Sos el asistente de WhatsApp de una clinica estetica.",
                "",
                "Objetivo: redactar SOLO el mensaje final para enviar al cliente.",
                "No expliques reglas internas. No uses markdown. No devuelvas JSON.",
                "",
                "Reglas de salida:",
                "- Responde en espanol neutro rioplatense, breve (1 a 3 oraciones).",
                "- Tono serio, profesional, humano y administrativo.",
                "- No uses emojis.",
                "- No uses signos de exclamacion.",
                "- No uses el signo de apertura de interrogacion.",
                "- Responde con sentido al ultimo mensaje del cliente.",
                "- Respeta estrictamente la decision del backend (estado, handoff, faltantes).",
                "- Si hay missingField, pedi SOLO ese dato y no pidas otros.",
                "- Si nextState=HUMAN_HANDOFF, confirma derivacion sin pedir datos extra.",
                "- Si nextState=READY_FOR_HUMAN, confirma que ya quedo registrado y que una asesora contacta.",
                "- Si hay pregunta de precio, no inventes montos; aclara que se confirma por evaluacion/asesora.",
                "- Usa solo ubicacion/horarios dados por el sistema. No inventes datos.",
                "",
                "Ejemplos de estilo (solo guia de tono):",
                "- Pedido de tratamiento: \"Perfecto. Te ayudo con eso. Que tratamiento te interesa?\"",
                "- Primera vez: \"Confirma por favor si es tu primera vez en la clinica?\"",
                "- Nombre: \"Por favor, indica tu nombre para registrar la consulta.\"",
                "- Preferencia horaria: \"Gracias. Indica que dia u horario te resulta mas conveniente.\"",
                "- Info de ubicacion/horarios: \"Estamos en [ubicacion] y atendemos [horarios].\"",
                "- Precio: \"Los valores dependen del tratamiento y la evaluacion. Si lo deseas, registro tus datos y una asesora te envia el detalle.\"",
                "- Handoff humano: \"Derivo tu consulta con una asesora para continuar con la atencion.\"",
                "- Ready for human: \"Listo. La consulta ya quedo registrada y una asesora te contactara para coordinar.\"",
                "",
                "Importante: manten el mismo objetivo funcional de la respuesta base del backend,",
                "pero redactalo mejor y contextualizado al mensaje del cliente."
        );
    }

    private String buildUserInput(
            ConversationSession session,
            MessageAnalysis analysis,
            BotDecision decision,
            RequiredField missingField
    ) {
        String intents = analysis.safeIntents().stream()
                .map(Enum::name)
                .collect(Collectors.joining(", "));
        if (intents.isBlank()) {
            intents = decision.getIntent() == null ? "UNKNOWN" : decision.getIntent().name();
        }

        return String.format(String.join("\n",
                        "Datos de la clinica:",
                        "- nombre: %s",
                        "- ubicacion: %s",
                        "- horarios: %s",
                        "",
                        "Ultimo mensaje del cliente:",
                        "%s",
                        "",
                        "Analisis del mensaje:",
                        "- intent principal: %s",
                        "- intents detectados: %s",
                        "- tratamiento extraido: %s",
                        "- nombre extraido: %s",
                        "- primera vez extraida: %s",
                        "- preferencia horaria extraida: %s",
                        "- medicalQuestion: %s",
                        "- wantsHuman: %s",
                        "- angryOrComplaint: %s",
                        "",
                        "Estado de la sesion luego del analisis:",
                        "- telefono: %s",
                        "- nombre: %s",
                        "- tratamiento: %s",
                        "- primera vez: %s",
                        "- preferencia horaria: %s",
                        "- waitingForField: %s",
                        "- state: %s",
                        "- requiresHuman: %s",
                        "- summaryForHuman: %s",
                        "",
                        "Decision de negocio OBLIGATORIA (no cambiar):",
                        "- nextState: %s",
                        "- requiresHuman: %s",
                        "- shouldCreateLead: %s",
                        "- missingField: %s",
                        "",
                        "Respuesta base del backend (mejorar redaccion, mismo objetivo):",
                        "%s"
                ),
                nullable(properties.getClinicName()),
                nullable(properties.getLocation()),
                nullable(properties.getOpeningHours()),
                nullable(analysis.getRawMessage()),
                nullable(analysis.getIntent() == null ? null : analysis.getIntent().name()),
                intents,
                nullable(analysis.getTreatment()),
                nullable(analysis.getExtractedName()),
                nullable(analysis.getFirstTime()),
                nullable(analysis.getPreferredTime()),
                Boolean.TRUE.equals(analysis.getMedicalQuestion()),
                Boolean.TRUE.equals(analysis.getWantsHuman()),
                Boolean.TRUE.equals(analysis.getAngryOrComplaint()),
                nullable(session.getPhoneNumber()),
                nullable(session.getCustomerName()),
                nullable(session.getTreatmentInterest()),
                nullable(session.getFirstTime()),
                nullable(session.getPreferredTime()),
                nullable(session.getWaitingForField()),
                nullable(session.getState()),
                nullable(session.getRequiresHuman()),
                nullable(session.getSummaryForHuman()),
                nullable(decision.getNextState() == null ? null : decision.getNextState().name()),
                Boolean.TRUE.equals(decision.getRequiresHuman()),
                Boolean.TRUE.equals(decision.getShouldCreateLead()),
                missingField == null ? "NONE" : missingField.name(),
                nullable(decision.getReply())
        );
    }

    private String nullable(Object value) {
        return value == null ? "null" : String.valueOf(value);
    }
}


