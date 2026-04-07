package com.oscar.sales.service;

import com.oscar.sales.entity.LlmResponse;
import com.oscar.sales.entity.ResponseAi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
public class LlmService {

    private final String apiKey;
    private final LlmClient llmClient;

    ObjectMapper objectMapper = new ObjectMapper();

    public LlmService(@Value("${groq.api.key}") String apiKey, LlmClient llmClient) {
        this.apiKey = apiKey;
        this.llmClient = llmClient;
    }

    public LlmResponse generate(String messages) {
        String url = "https://api.groq.com/openai/v1/chat/completions";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = Map.of(
                "model", "llama-3.1-8b-instant",
                "messages", List.of(Map.of("role", "user", "content", messages)),
                "functions", getFunctions(),
                "function_call", "auto",
                "temperature", 0.7
        );
        try {
            ResponseAi responseAi = llmClient.callLlm(url, body, headers, ResponseAi.class);
            System.out.println("Respuesta cruda del LLM en LLMSERVICE: " + objectMapper.writeValueAsString(responseAi));
            if (responseAi == null || responseAi.getChoices() == null || responseAi.getChoices().isEmpty()) {
                return LlmResponse.simpleError("No se pudo obtener respuesta del asistente. Intenta de nuevo más tarde.");
            }
            return LlmResponse.fromAi(responseAi);
        } catch (Exception e) {
            System.err.println("Error al llamar al LLM: " + e.getMessage());
            return LlmResponse.simpleError("Ocurrió un error al procesar tu solicitud. Intenta de nuevo más tarde.");
        }
    }

    public String generateNaturalResponse(String response, String userMessage) {
        String prompt = """
                Eres un asistente de ventas por WhatsApp.
                
                Convierte el siguiente resultado en una respuesta natural, clara y amable.
                
                REGLAS:
                - Responde en español
                - Sé breve
                - Usa tono conversacional
                - No menciones funciones ni backend
                - No inventes información, solo responde con lo que tienes en el resultado
                
                Mensaje del usuario:
                """ + userMessage + """
                
                Resultado del sistema:
                """ + response;

        String url = "https://api.groq.com/openai/v1/chat/completions";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> request = Map.of(
                "model", "llama-3.1-8b-instant",
                "messages", List.of(
                        Map.of("role", "system", "content", prompt)
                ),
                "temperature", 0.7
        );
        try {
            ResponseAi responseAi = llmClient.callLlm(url, request, headers, ResponseAi.class);
            if (responseAi != null && responseAi.getChoices() != null && !responseAi.getChoices().isEmpty()) {
                return responseAi.getChoices().get(0).getMessage().getContent();
            } else {
                return "No se pudo obtener respuesta natural del asistente.";
            }
        } catch (Exception e) {
            System.err.println("Error al llamar al LLM para respuesta natural: " + e.getMessage());
            return "Ocurrió un error al procesar tu solicitud para respuesta natural.";
        }
    }

    private List<Map<String, Object>> getFunctions() {
        return List.of(
                Map.of(
                        "name", "create_or_update_quote",
                        "description", "Crea, edita o elimina productos de una cotización según la operación indicada en cada producto.",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "items", Map.of(
                                                "type", "array",
                                                "items", Map.of(
                                                        "type", "object",
                                                        "properties", Map.of(
                                                                "operation", Map.of(
                                                                        "type", "string",
                                                                        "description", "La operación a realizar con este producto: add, edit, remove"
                                                                ),
                                                                "product", Map.of("type", "string"),
                                                                "quantity", Map.of("type", "integer"),
                                                                "color", Map.of("type", "string"),
                                                                "size", Map.of("type", "string")
                                                        ),
                                                        "required", List.of("operation", "product")
                                                )
                                        )
                                ),
                                "required", List.of("items")
                        )
                ),
                Map.of(
                        "name", "product_list",
                        "description", "Lista todos los productos disponibles que vendemos",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(),
                                "required", List.of()
                        )
                ),
                Map.of(
                        "name", "update_quote",
                        "description", "Actualiza una cotización existente",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "quote_id", Map.of("type", "string"),
                                        "product", Map.of("type", "string"),
                                        "color", Map.of("type", "string"),
                                        "size", Map.of("type", "string"),
                                        "quantity", Map.of("type", "integer"),
                                        "userId", Map.of("type", "string")
                                ),
                                "required", List.of("quote_id", "userId")
                        )
                ),
                Map.of(
                        "name", "confirm_order",
                        "description", "Confirma un pedido o una cotización existente",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "quote_id", Map.of("type", "string")
                                ),
                                "required", List.of("quote_id")
                        )
                ),
                Map.of(
                        "name", "active_quote",
                        "description", "Obtiene un resumen de la cotización activa de un usuario, si no tiene una cotización activa, responde que no tiene cotización activa",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "userId", Map.of("type", "string")
                                ),
                                "required", List.of("userId")
                        )
                ),
                Map.of(
                        "name", "cancel_quote",
                        "description", "Consulta y cancela la cotización activa de un usuario, si no tiene una cotización activa, responde que no tiene cotización activa",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "userId", Map.of("type", "string")
                                ),
                                "required", List.of("userId")
                        )
                ),
                Map.of(
                        "name", "order_status",
                        "description", "Consulta el estado, resumen, información de un pedido u orden específico por su ID",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "orderId", Map.of("type", "string")
                                ),
                                "required", List.of("orderId")
                        )
                ),
                Map.of(
                        "name", "orders_by_customer",
                        "description", "Consulta las órdenes o pedidos confirmados de un cliente por su ID",
                        "parameters", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "userId", Map.of("type", "string")
                                ),
                                "required", List.of("userId")
                        )
                )
        );
    }

}
