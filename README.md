# Sales AI Agent

## Descripción General

Sales AI Agent es una API backend en Java (Spring Boot) que implementa un **agente conversacional de ventas**. El agente puede interactuar con usuarios (por ejemplo, vía Telegram), entender sus solicitudes, consultar y modificar información de productos, cotizaciones y pedidos, y ejecutar funciones del backend usando modelos LLM (OpenAI, Groq, Ollama, etc.).

---

## Estructura del Proyecto

```
src/main/java/com/oscar/sales/
│
├── controller/         # Controladores REST (entrada de la API)
│   └── ChatController.java
│
├── dto/                # Objetos de transferencia de datos
│   ├── ChatRequestDTO.java
│   └── ResponseLocalDTO.java
│
├── entity/             # Entidades JPA (mapeo a base de datos)
│   ├── ConversationMessage.java
│   ├── Customer.java
│   ├── LlmResponse.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── Product.java
│   ├── Quote.java
│   ├── QuoteItem.java
│   └── ResponseAi.java
│
├── repository/         # Repositorios JPA (acceso a datos)
│   └── ...Repository.java
│
├── service/            # Lógica de negocio y servicios IA
│   ├── AiAgentService.java
│   ├── ConversationMessageService.java
│   ├── CustomerService.java
│   ├── FunctionRouterService.java
│   ├── LlmClient.java
│   ├── LlmService.java
│   ├── OrderItemService.java
│   ├── OrderService.java
│   ├── ProductService.java
│   ├── QuoteItemService.java
│   ├── QuoteService.java
│   ├── TelegramBot.java
│   └── TelegramBotConfig.java
│
├── utils/              # Utilidades (ej: PromptBuilder)
│
└── resources/
    └── application.yaml
```

---

## Principales Funcionalidades

### 1. Chat Conversacional
- **Endpoint:** `POST /api/chat`
- **Entrada:** Mensaje del usuario y su ID.
- **Salida:** Respuesta generada por la IA, que puede ser texto natural o el resultado de una función del backend.

### 2. Agente IA (AiAgentService)
- Procesa el mensaje del usuario, consulta el historial, reglas y contexto.
- Construye el prompt y lo envía al modelo LLM.
- Si el modelo solicita una función (`function_call`), ejecuta la función correspondiente en el backend y responde al usuario.
- Guarda el historial de la conversación.

### 3. Funciones soportadas por el agente
- **product_list:** Lista todos los productos disponibles.
- **create_or_update_quote:** Agrega, edita o elimina productos de una cotización. Cada producto puede tener su propia operación (`add`, `edit`, `remove`).
- **update_quote:** Actualiza una cotización existente.
- **confirm_order:** Confirma un pedido o cotización.
- **active_quote:** Consulta la cotización activa de un usuario.
- **cancel_quote:** Cancela la cotización activa de un usuario.

### 4. Persistencia y entidades
- **ConversationMessage:** Guarda el historial de mensajes entre usuario y asistente.
- **Customer, Product, Quote, Order, ...:** Entidades de negocio para clientes, productos, cotizaciones y pedidos.

### 5. Integración con LLMs
- **LlmService:** Centraliza la comunicación con el modelo LLM (OpenAI, Groq, Ollama, etc.).
- **LlmClient:** Cliente reutilizable para hacer peticiones HTTP a cualquier modelo.
- **PromptBuilder:** Construye prompts personalizados con reglas, contexto y mensajes previos.

### 6. Ruteo de funciones (FunctionRouterService)
- Recibe el nombre de la función y los argumentos, y ejecuta la lógica correspondiente en los servicios de negocio.

---

## Ejemplo de Flujo

1. El usuario envía: "Agrega 2 camisas y elimina los pantalones de mi cotización."
2. El agente IA:
   - Consulta el historial y contexto.
   - Construye el prompt y lo envía al LLM.
   - El LLM responde con una llamada a la función `create_or_update_quote` con dos items: uno con operación `add` y otro con `remove`.
   - El backend ejecuta ambas operaciones y responde al usuario con un mensaje natural.

---

## Configuración y Extensibilidad

- **Modelos soportados:** Puedes cambiar fácilmente entre Groq, OpenAI o modelos locales (Ollama) modificando la URL y el body en `LlmService` y `LlmClient`.
- **Nuevas funciones:** Solo agrega la definición en `LlmService.getFunctions()` y la lógica en `FunctionRouterService`.
- **Reglas y contexto:** Personalizables en `AiAgentService` y `PromptBuilder`.

---

## Ejemplo de Request

```json
POST /api/chat
{
  "userMessage": "Quiero cotizar 3 gorras rojas",
  "userId": "usuario123"
}
```

---

## Buenas prácticas implementadas

- Manejo de errores y respuestas amigables al usuario.
- Separación de responsabilidades (controlador, servicios, entidades, repositorios).
- Centralización de la lógica de conexión a modelos LLM.
- Soporte para operaciones múltiples y complejas en cotizaciones.
- Fácil extensión para nuevos modelos o funciones.

---

## ¿Cómo extender?

- **Agregar un nuevo modelo:** Implementa un nuevo método en `LlmClient` o ajusta la URL y body.
- **Agregar una nueva función:** Define la función en `getFunctions()` y su lógica en `FunctionRouterService`.
- **Personalizar reglas:** Modifica la lista de reglas en `AiAgentService`.

---

## Troubleshooting

- **Errores de tokens/contexto:** Si el contexto es muy grande, puede quemar tokens y limitar la respuesta del modelo. Mantén el contexto lo más conciso posible.
- **Errores de integración LLM:** Verifica la URL, modelo y formato del body en `LlmService` y `LlmClient`.
- **Errores de base de datos:** Asegúrate de que los campos de las entidades coincidan en tipo y longitud con la base de datos.

---

## Pasos para ejecutar:

1. Clona el repositorio y abre el proyecto en tu IDE.
2. Configura la conexión a tu base de datos en `application.yaml`.
3. Agrega tus claves de API para los modelos LLM en `application.yaml`.
4. Ejecuta la aplicación Spring Boot.
5. Prueba el endpoint `/api/chat` con un cliente HTTP (Postman, curl, etc.).
6. Puedes también probar con un bot de Telegram asignando las variables de entorno necesarias para la integración.

**Con Docker:**
1. Construye la imagen: `docker build -t sales-ai-agent .`
2. Exporta las variables de entorno necesarias (DB, API keys).
3. Ejecuta el contenedor: `docker run -p 8080:8080 --env-file .env sales-ai-agent`
4. Prueba el endpoint `/api/chat` como se indicó anteriormente.

**Con Docker Compose:**
1. Usa el archivo `docker-compose.yml` con la configuración de tu base de datos
2. Ejecuta: `docker-compose up`
3. Prueba el endpoint `/api/chat` como se indicó anteriormente.

## Futuras Mejoras Planificadas
- Rol de administrador para gestionar productos, cotizaciones y pedidos.
- Reportes de ventas y actividad del agente.
- Control de inventario en tiempo real.
- Soporte para múltiples canales (WhatsApp, Telegram, etc.).

## Licencia

MIT

