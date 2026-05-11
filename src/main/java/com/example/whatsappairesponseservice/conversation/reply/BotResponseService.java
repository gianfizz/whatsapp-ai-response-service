package com.example.whatsappairesponseservice.conversation.reply;

import com.example.whatsappairesponseservice.config.BeautyBotProperties;
import com.example.whatsappairesponseservice.conversation.state.ConversationState;
import com.example.whatsappairesponseservice.conversation.state.Intent;
import com.example.whatsappairesponseservice.conversation.state.RequiredField;
import com.example.whatsappairesponseservice.conversation.model.BotDecision;
import com.example.whatsappairesponseservice.conversation.model.ConversationSession;
import com.example.whatsappairesponseservice.conversation.model.MessageAnalysis;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class BotResponseService {

    private final BeautyBotProperties properties;

    public BotDecision askFor(RequiredField field, ConversationSession session, MessageAnalysis analysis) {
        switch (field) {
            case TREATMENT:
                return askTreatment(analysis);
            case FIRST_TIME:
                return askFirstTime(analysis);
            case NAME:
                return askName(analysis);
            case PREFERRED_TIME:
                return askPreferredTime(session, analysis);
            default:
                return askTreatment(analysis);
        }
    }

    public BotDecision handoffToHuman(ConversationSession session, MessageAnalysis analysis) {
        String reply;
        switch (analysis.getIntent()) {
            case MEDICAL_QUESTION:
                reply = random(List.of(
                        "Para esta consulta te va a asistir mejor una asesora o un profesional. Derivo el caso para continuidad.",
                        "Esta consulta requiere evaluacion profesional. Derivo tu mensaje para seguimiento por una asesora.",
                        "Para darte una respuesta precisa en este punto, derivo la conversacion con una asesora."
                ));
                break;
            case HUMAN_REQUEST:
                reply = random(List.of(
                        "De acuerdo. Derivo la conversacion con una asesora para continuar.",
                        "Perfecto. Te comunico con una asesora para seguir con la gestion.",
                        "Entendido. Dejo el caso derivado para atencion de una asesora."
                ));
                break;
            case RESCHEDULE:
                reply = random(List.of(
                        "Para reprogramar tu turno, derivo el caso con una asesora para revisar disponibilidad.",
                        "Perfecto. Te comunico con una asesora para gestionar opciones de reprogramacion.",
                        "Entendido. Dejo tu solicitud derivada para cambiar el turno segun agenda."
                ));
                break;
            case CANCEL:
                reply = random(List.of(
                        "Derivo tu solicitud con una asesora para gestionar la cancelacion.",
                        "Entendido. Te comunico con una asesora para avanzar con la cancelacion.",
                        "Perfecto. Dejo el caso derivado para cancelar el turno."
                ));
                break;
            default:
                reply = random(List.of(
                        "Derivo la consulta con una asesora para una atencion mas precisa.",
                        "Dejo el caso en gestion con una asesora para continuar.",
                        "Te comunico con una asesora para darte seguimiento."
                ));
                break;
        }

        return BotDecision.builder()
                .reply(reply)
                .nextState(ConversationState.HUMAN_HANDOFF)
                .intent(analysis.getIntent())
                .requiresHuman(true)
                .shouldCreateLead(false)
                .summaryForHuman(buildSummary(session))
                .build();
    }

    public BotDecision readyForHuman(ConversationSession session, MessageAnalysis analysis) {
        String firstTimeText = Boolean.TRUE.equals(session.getFirstTime())
                ? "que es tu primera consulta en la clinica"
                : "que ya eres paciente de la clinica";

        String reply = random(List.of(
                "Perfecto" + nameSuffix(session) + ". Registro que deseas consultar por "
                        + session.getTreatmentInterest()
                        + ", " + firstTimeText
                        + " y que prefieres " + session.getPreferredTime()
                        + ". Una asesora te contactara para continuar.",
                "Listo" + nameSuffix(session) + ". Queda registrado que te interesa "
                        + session.getTreatmentInterest()
                        + ", " + firstTimeText
                        + " y que te resulta conveniente " + session.getPreferredTime()
                        + ". Una asesora te contactara para coordinar.",
                "Registro completo" + nameSuffix(session) + ". Queda cargado que consultas por "
                        + session.getTreatmentInterest()
                        + ", " + firstTimeText
                        + " y con preferencia " + session.getPreferredTime()
                        + ". Una asesora te escribira para avanzar."
        ));

        return BotDecision.builder()
                .reply(reply)
                .nextState(ConversationState.READY_FOR_HUMAN)
                .intent(analysis.getIntent())
                .requiresHuman(true)
                .shouldCreateLead(true)
                .summaryForHuman(buildSummary(session))
                .build();
    }

    private BotDecision askTreatment(MessageAnalysis analysis) {
        String reply = random(List.of(
                "Hola. Te ayudo con la gestion de tu consulta. Que tratamiento te interesa?",
                "Hola. Para continuar, indica que tratamiento te interesa consultar.",
                "Hola. Indica que tratamiento deseas consultar y te acompano con la gestion."
        ));

        return collecting(reply, analysis.getIntent());
    }

    private BotDecision askFirstTime(MessageAnalysis analysis) {
        String reply = random(List.of(
                "Perfecto. Es tu primera vez en la clinica?",
                "Para registrarlo correctamente, confirma si es tu primera vez en la clinica?",
                "Confirma por favor si ya eres paciente de la clinica o si es tu primera consulta?"
        ));

        return collecting(reply, analysis.getIntent());
    }

    private BotDecision askName(MessageAnalysis analysis) {
        String reply = random(List.of(
                "Perfecto. Indica tu nombre para registrar la consulta.",
                "Por favor, indica tu nombre para dejar el registro.",
                "Necesito tu nombre para continuar con la gestion de la consulta."
        ));

        return collecting(reply, analysis.getIntent());
    }

    private BotDecision askPreferredTime(ConversationSession session, MessageAnalysis analysis) {
        String reply = random(List.of(
                "Gracias" + nameSuffix(session) + ". Indica un dia u horario de preferencia. Si lo deseas, una asesora puede contactarte para coordinar.",
                "Gracias" + nameSuffix(session) + ". Cual es tu disponibilidad horaria para la consulta?",
                "Para completar el registro, indicanos que dia u horario te resulta mas conveniente."
        ));

        return collecting(reply, analysis.getIntent());
    }

    public BotDecision answerInformational(MessageAnalysis analysis) {
        List<String> parts = new ArrayList<>();
        if (analysis.hasIntent(Intent.GREETING)) {
            parts.add(random(List.of(
                    "Hola.",
                    "Buen dia.",
                    "Hola, gracias por escribir."
            )));
        }
        if (analysis.hasIntent(Intent.LOCATION_QUESTION)) {
            parts.add(random(List.of(
                    "Estamos en " + properties.getLocation() + ".",
                    "La sede se encuentra en " + properties.getLocation() + ".",
                    "La clinica esta en " + properties.getLocation() + "."
            )));
        }
        if (analysis.hasIntent(Intent.OPENING_HOURS_QUESTION)) {
            parts.add(random(List.of(
                    "Atendemos " + properties.getOpeningHours() + ".",
                    "El horario de atencion es " + properties.getOpeningHours() + ".",
                    "Nuestros horarios de atencion son " + properties.getOpeningHours() + "."
            )));
        }
        if (analysis.hasIntent(Intent.PRICE_QUESTION)) {
            parts.add(random(List.of(
                    "Los valores pueden variar segun el tratamiento y la evaluacion.",
                    "El precio depende del tratamiento y de la evaluacion profesional.",
                    "Los costos se confirman en funcion del tratamiento y de la evaluacion."
            )));
        }

        if (parts.isEmpty()) {
            parts.add(random(List.of(
                    "Indicanos que informacion necesitas y te ayudo.",
                    "Indica que necesitas consultar y te respondo.",
                    "Estoy para ayudarte con la informacion que necesites."
            )));
        } else if (analysis.hasIntent(Intent.PRICE_QUESTION)) {
            parts.add(random(List.of(
                    "Si lo deseas, puedo registrar tus datos y una asesora te envia el detalle.",
                    "Si estas de acuerdo, dejo tu consulta registrada para que una asesora te contacte.",
                    "Tambien podemos registrar tus datos para que una asesora te comparta la informacion exacta."
            )));
        } else {
            parts.add(random(List.of(
                    "Si lo deseas, tambien puedo registrar una consulta para que te contacten.",
                    "Si te parece, continuamos y dejo la consulta registrada.",
                    "Tambien puedo tomar tus datos y dejar la solicitud en gestion."
            )));
        }

        return collecting(String.join(" ", parts), analysis.getIntent());
    }

    private BotDecision collecting(String reply, Intent intent) {
        return BotDecision.builder()
                .reply(reply)
                .nextState(ConversationState.COLLECTING_DATA)
                .intent(intent)
                .requiresHuman(false)
                .shouldCreateLead(false)
                .build();
    }

    private String buildSummary(ConversationSession session) {
        return "%s consulto por %s. Primera vez: %s. Preferencia horaria: %s. Telefono: %s."
                .formatted(
                        emptyAsPending(session.getCustomerName()),
                        emptyAsPending(session.getTreatmentInterest()),
                        session.getFirstTime() == null ? "pendiente" : session.getFirstTime() ? "si" : "no",
                        emptyAsPending(session.getPreferredTime()),
                        session.getPhoneNumber()
                );
    }

    private String emptyAsPending(String value) {
        return value == null || value.isBlank() ? "pendiente" : value;
    }

    private String nameSuffix(ConversationSession session) {
        return session.getCustomerName() == null || session.getCustomerName().isBlank()
                ? ""
                : ", " + session.getCustomerName();
    }

    private String random(List<String> options) {
        return options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }
}
