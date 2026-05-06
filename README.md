# beauty-bot-mvp

MVP de bot de WhatsApp para una clinica estetica.

Objetivo del MVP:

- Responder rapido por WhatsApp.
- Captar intencion.
- Pedir datos basicos.
- Dejar encaminado el turno hasta que responda una persona.

## Stack

- Java 21
- Spring Boot 3.3.5
- PostgreSQL (deploy) / H2 en memoria (fallback local)
- Analisis por reglas + redaccion final con IA (opcional)
- Dockerfile multi-stage
- MapStruct para mapeos entre capas

## Arquitectura en capas

```text
controller (DTO)
  -> service (MODEL)
     -> repository (MODEL <-> ENTITY con MapStruct)
        -> dao (JPA ENTITY)
```

## Flujo tecnico

```text
POST /chat/test
  -> ChatController (DTO request/response)
  -> ChatService (MODEL)
  -> ConversationService.getOrCreate(phoneNumber)
  -> saveInbound
  -> MessageAnalyzer (RuleBasedMessageAnalyzer)
  -> ConversationOrchestrator
       -> HandoffPolicy / MissingDataResolver / BotResponseService
  -> ConversationService.applyDecision
  -> OpenAiReplyService (si beauty-bot.ai.enabled=true y hay api-key)
       -> usa mensaje + analisis + estado + decision para redactar el reply final
       -> si falla, usa reply base del backend (fallback)
  -> saveOutbound
  -> LeadService si ya estan los datos minimos
```

## Como correr

```bash
mvn spring-boot:run
```

La app levanta en:

```text
http://localhost:8080/beauty-bot
```

Para forzar PostgreSQL local:

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/beautybot"
$env:SPRING_DATASOURCE_USERNAME="postgres"
$env:SPRING_DATASOURCE_PASSWORD="postgres"
```

## Probar sin IA

Por defecto, la IA viene apagada:

```yaml
beauty-bot:
  ai:
    enabled: false
```

Esto usa respuestas base del backend y analisis por reglas, sin consumir tokens.

Request:

```http
POST http://localhost:8080/beauty-bot/chat/test
Content-Type: application/json
```

```json
{
  "phoneNumber": "5491123456789",
  "message": "Hola, soy Florencia, quiero turno para botox el viernes a la tarde"
}
```

## Activar IA

Setear variable de entorno:

```bash
export OPENAI_API_KEY="tu_api_key"
```

En Windows PowerShell:

```powershell
$env:OPENAI_API_KEY="tu_api_key"
```

Y cambiar config:

```yaml
beauty-bot:
  ai:
    enabled: true
    base-url: "https://api.openai.com/v1"
    api-key: ${OPENAI_API_KEY:}
    model: "gpt-5.4-mini"
```

Tambien podes arrancar con property:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--beauty-bot.ai.enabled=true"
```

## Que hace la IA en este MVP

La IA se usa para redactar la respuesta final al cliente con contexto completo:

- mensaje del usuario,
- analisis estructurado por reglas,
- estado actual de la sesion,
- decision de negocio del backend (handoff, faltantes, ready).

La decision funcional la sigue tomando el backend. La IA solo mejora redaccion y contexto.

## Endpoints

### Chat test

```http
POST /beauty-bot/chat/test
```

### Ver leads

```http
GET /beauty-bot/leads
```

### WhatsApp webhook (Meta Cloud API)

```http
GET  /beauty-bot/whatsapp/webhook
POST /beauty-bot/whatsapp/webhook
```

## Integracion con WhatsApp Cloud API

Configurar variables de entorno:

```powershell
$env:OPENAI_API_KEY="tu_api_key"
$env:WHATSAPP_VERIFY_TOKEN="token_verificacion_webhook"
$env:WHATSAPP_ACCESS_TOKEN="token_de_acceso_meta"
$env:WHATSAPP_PHONE_NUMBER_ID="phone_number_id_meta"
```

Config minima en `application.yml`:

```yaml
beauty-bot:
  whatsapp:
    enabled: true
    verify-token: ${WHATSAPP_VERIFY_TOKEN:}
    access-token: ${WHATSAPP_ACCESS_TOKEN:}
    phone-number-id: ${WHATSAPP_PHONE_NUMBER_ID:}
    base-url: "https://graph.facebook.com/v22.0"
```

Luego:

1. Exponer local con un tunel HTTPS (ej. `ngrok http 8080`).
2. En Meta Developers, setear callback URL: `https://<tu-url-publica>/beauty-bot/whatsapp/webhook`.
3. Usar el mismo `verify-token` para la verificacion.
4. Suscribirse al evento `messages` del webhook.

Con eso, los mensajes entrantes de WhatsApp se procesan por `ChatService` y la respuesta se envia por Cloud API.

## Primer Deploy (Railway o Render)

### 1) Build con Docker

Este repo ya incluye `Dockerfile` y `.dockerignore`.

### 2) Base de datos

Crear un PostgreSQL administrado (Railway Postgres o Render Postgres).

### 3) Variables de entorno minimas

```text
PORT=8080
SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:<port>/<db>
SPRING_DATASOURCE_USERNAME=<user>
SPRING_DATASOURCE_PASSWORD=<password>
SPRING_JPA_HIBERNATE_DDL_AUTO=update

BEAUTY_BOT_AI_ENABLED=true|false
OPENAI_API_KEY=<tu_key_si_ai_activa>
```

Opcionales para WhatsApp:

```text
WHATSAPP_VERIFY_TOKEN=...
WHATSAPP_ACCESS_TOKEN=...
WHATSAPP_PHONE_NUMBER_ID=...
```

### 4) Railway (resumen)

1. `New Project` -> `Deploy from GitHub Repo`.
2. Agregar servicio PostgreSQL.
3. Configurar variables de entorno del servicio web.
4. Deploy; health check con `GET /beauty-bot/leads`.

### 5) Render (resumen)

1. `New +` -> `Web Service` desde GitHub (Docker).
2. Crear PostgreSQL en Render.
3. Copiar URL JDBC/user/pass a variables del web service.
4. Deploy; probar `POST /beauty-bot/chat/test`.

## Clases principales

```text
ai/
  MessageAnalyzer.java
  RuleBasedMessageAnalyzer.java
  openai/
    OpenAiReplyService.java
    OpenAiReplyRequestFactory.java
    OpenAiResponseParser.java

orchestrator/
  ConversationOrchestrator.java

resolver/
  MissingDataResolver.java

policy/
  HandoffPolicy.java

response/
  BotResponseService.java

service/
  ChatService.java
  ConversationService.java
  LeadService.java

mapper/
  *Mapper.java

entity/
  *Entity.java

repository/
  *ModelRepository.java

dao/
  *Dao.java
```

## Nota importante

Para este MVP, el bot no agenda automaticamente. Solo deja el lead listo para que una asesora confirme disponibilidad.
