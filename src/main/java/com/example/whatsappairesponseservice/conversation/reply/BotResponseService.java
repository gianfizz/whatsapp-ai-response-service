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
                        "Para eso te va a orientar mejor una asesora o el profesional. Te dejo la consulta derivada.",
                        "Ese tipo de consulta te la puede responder mejor una asesora o el profesional. Ya te la derivo.",
                        "Para darte una respuesta precisa en eso, te derivo con una asesora o el profesional."
                ));
                break;
            case HUMAN_REQUEST:
                reply = random(List.of(
                        "Claro, ya te dejo derivado con una asesora.",
                        "Perfecto, ahora mismo te paso con una asesora.",
                        "Dale, te conecto con una asesora para seguir por ahi."
                ));
                break;
            case RESCHEDULE:
                reply = random(List.of(
                        "Dale, para reprogramar tu turno te derivo con una asesora para revisar disponibilidad real.",
                        "Perfecto, te paso con una asesora para ver opciones de reprogramacion.",
                        "Buenisimo, lo derivamos con una asesora para cambiar el turno segun agenda."
                ));
                break;
            case CANCEL:
                reply = random(List.of(
                        "Dale, te derivo con una asesora para ayudarte con la cancelacion.",
                        "Entendido, te paso con una asesora para gestionar la cancelacion.",
                        "Perfecto, te conecto con una asesora para cancelar el turno."
                ));
                break;
            default:
                reply = random(List.of(
                        "Te derivo con una asesora para ayudarte mejor.",
                        "Si queres, te paso con una asesora para resolverlo bien.",
                        "Para ayudarte mejor, te conecto con una asesora."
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
                ? "que es tu primera vez"
                : "que ya sos paciente de la clinica";

        String reply = random(List.of(
                "Perfecto" + nameSuffix(session) + ". Dejo registrado que queres consultar por "
                        + session.getTreatmentInterest()
                        + ", " + firstTimeText
                        + " y que preferis " + session.getPreferredTime()
                        + ". Una asesora te va a escribir para confirmarte disponibilidad.",
                "Genial" + nameSuffix(session) + ". Ya anote que te interesa "
                        + session.getTreatmentInterest()
                        + ", " + firstTimeText
                        + " y que te conviene " + session.getPreferredTime()
                        + ". Una asesora te contacta para coordinar.",
                "Listo" + nameSuffix(session) + ". Me queda cargado que consultas por "
                        + session.getTreatmentInterest()
                        + ", " + firstTimeText
                        + " y con preferencia " + session.getPreferredTime()
                        + ". En breve te escribe una asesora para avanzar."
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
                "Hola, como estas? Te ayudo a coordinar tu consulta. Que tratamiento te interesa?",
                "Hola, te ayudo con la consulta. Sobre que tratamiento querias averiguar?",
                "Hola. Que tratamiento te gustaria consultar?"
        ));

        return collecting(reply, analysis.getIntent());
    }

    private BotDecision askFirstTime(MessageAnalysis analysis) {
        String reply = random(List.of(
                "Perfecto. Es la primera vez que consultas en nuestra clinica?",
                "Dale. Seria tu primera vez con nosotros?",
                "Genial. Ya sos paciente de la clinica o seria tu primera vez?"
        ));

        return collecting(reply, analysis.getIntent());
    }

    private BotDecision askName(MessageAnalysis analysis) {
        String reply = random(List.of(
                "Genial. Me decis tu nombre?",
                "Perfecto. A nombre de quien dejamos la consulta?",
                "Dale. Me pasas tu nombre asi lo dejo registrado?"
        ));

        return collecting(reply, analysis.getIntent());
    }

    private BotDecision askPreferredTime(ConversationSession session, MessageAnalysis analysis) {
        String reply = random(List.of(
                "Gracias" + nameSuffix(session) + ". Tenes algun dia u horario de preferencia? Si no, puedo dejarlo para que una asesora te contacte.",
                "Buenisimo" + nameSuffix(session) + ". Hay algun horario que te quede mejor, o preferis que una asesora te escriba para coordinar?",
                "Dale" + nameSuffix(session) + ". Cuando te quedaria comodo venir? Si no tenes preferencia, te dejo para que una asesora te contacte."
        ));

        return collecting(reply, analysis.getIntent());
    }

    public BotDecision answerInformational(MessageAnalysis analysis) {
        List<String> parts = new ArrayList<>();
        if (analysis.hasIntent(Intent.GREETING)) {
            parts.add(random(List.of(
                    "Hola, como estas?",
                    "Hola! Como va?",
                    "Hola, todo bien?"
            )));
        }
        if (analysis.hasIntent(Intent.LOCATION_QUESTION)) {
            parts.add(random(List.of(
                    "Estamos en " + properties.getLocation() + ".",
                    "Nos encontras en " + properties.getLocation() + ".",
                    "La clinica esta en " + properties.getLocation() + "."
            )));
        }
        if (analysis.hasIntent(Intent.OPENING_HOURS_QUESTION)) {
            parts.add(random(List.of(
                    "Atendemos " + properties.getOpeningHours() + ".",
                    "Nuestros horarios son " + properties.getOpeningHours() + ".",
                    "Estamos atendiendo en este horario: " + properties.getOpeningHours() + "."
            )));
        }
        if (analysis.hasIntent(Intent.PRICE_QUESTION)) {
            parts.add(random(List.of(
                    "Los valores pueden variar segun el tratamiento y la evaluacion.",
                    "El precio depende del tratamiento y de la evaluacion profesional.",
                    "Los costos se confirman segun el tratamiento que necesites y la evaluacion."
            )));
        }

        if (parts.isEmpty()) {
            parts.add(random(List.of(
                    "Si queres, te ayudo con la info que necesites.",
                    "Contame que info buscas y te doy una mano.",
                    "Decime que queres saber y te respondo."
            )));
        } else if (analysis.hasIntent(Intent.PRICE_QUESTION)) {
            parts.add(random(List.of(
                    "Si queres, te tomo los datos y una asesora te pasa la info correcta.",
                    "Si te parece, te registro y una asesora te comparte valores segun tu caso.",
                    "Tambien puedo dejar tus datos para que una asesora te pase la informacion exacta."
            )));
        } else {
            parts.add(random(List.of(
                    "Si queres, tambien puedo ayudarte a dejar una consulta registrada.",
                    "Si te sirve, te ayudo a registrar una consulta para que te contacten.",
                    "Tambien puedo tomar tus datos y dejar la consulta cargada."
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


