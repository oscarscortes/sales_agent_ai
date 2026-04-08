package com.oscar.sales.service;

import com.oscar.sales.entity.Customer;
import com.oscar.sales.entity.LlmResponse;
import com.oscar.sales.utils.PromptBuilder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
public class AiAgentService {

    private final LlmService llmService;
    private final FunctionRouterService functionRouter;
    private final ConversationMessageService conversationService;
    private final CustomerService customerService;

    ObjectMapper objectMapper = new ObjectMapper();

    public AiAgentService(LlmService llmService, FunctionRouterService functionRouter, ConversationMessageService conversationService, CustomerService customerService) {
        this.llmService = llmService;
        this.functionRouter = functionRouter;
        this.conversationService = conversationService;
        this.customerService = customerService;
    }

    /**
     * Procesa un mensaje del usuario.
     *
     * @param userMessage mensaje enviado por el usuario
     * @param userId      id del usuario (WhatsApp ID, por ejemplo)
     * @return respuesta final de la IA o resultado de la función
     */
    public String process(String userMessage, String userId) {

        Customer customer = this.customerService.getOrCreateCustomer(userId);

        List<Map<String, String>> history = this.conversationService.getRecentMessages(customer.getId());

        String context = "Usuario ID: " + customer.getId() + "\n";

        String messages = PromptBuilder.buildPrompt(userMessage, getRules(), context, history);

        LlmResponse response = this.llmService.generate(messages);

        this.conversationService.saveMessage(customer.getId(), "user", userMessage);

        String finalResponse;

        if (response.isFunctionCall()) {
            finalResponse = functionRouter.execute(
                    response.getFunctionName(),
                    response.getArguments(),
                    customer.getId()
            );

            this.conversationService.saveMessage(customer.getId(), "assistant", finalResponse);
        } else if (!response.isFunctionCall()
                && response.getText() != null
                && !response.getText().isBlank()
                && !response.getText().isEmpty()
                && response.getText().startsWith("<")
                && response.getText().endsWith("</function>")) {
            // Si el LLM responde con una función al inicio y termina con </function>, la extraemos y ejecutamos
            String functionName = response.getText().substring("<".length(), response.getText().indexOf(">")).trim();
            String argumentsStr = response.getText().substring(response.getText().indexOf(">") + "</function>".length()).trim();
            Map<String, Object> arguments;
            try {
                arguments = objectMapper.readValue(argumentsStr, Map.class);
                finalResponse = functionRouter.execute(functionName, arguments, customer.getId());
                this.conversationService.saveMessage(customer.getId(), "assistant", finalResponse);
            } catch (Exception e) {
                finalResponse = "Error al parsear los argumentos de la función: " + e.getMessage();
                this.conversationService.saveMessage(customer.getId(), "assistant", finalResponse);
            }
        } else if (response.getText() != null && response.getText().contains("function") && !response.isFunctionCall()) {
            return process(userMessage, userId);
        } else if (response.getText() != null
                && response.getFunctionName() != null
                && response.getText().contains(response.getFunctionName()) && !response.isFunctionCall()) {
            return  process(userMessage, userId);
        } else {
            finalResponse = response.getText();
            this.conversationService.saveMessage(customer.getId(), "assistant", finalResponse);
        }

        return this.llmService.generateNaturalResponse(finalResponse, userMessage);
//        return finalResponse;
    }

    private List<String> getRules() {
        return List.of(
                "Si el usuario quiere realizar una acción, RESPONDE ÚNICAMENTE con el JSON de la función.",
                "Si el usuario solo saluda o pregunta algo general, responde en el campo 'mensaje'.",
                "NUNCA menciones el nombre de la función al usuario.",
                "NUNCA inventes datos ni información. Si no tienes información suficiente para ejecutar una función, responde con un mensaje claro pidiendo los datos necesarios al usuario.",
                "No inventes productos, usa las funciones para obtener la información real del sistema."
                );
//        return List.of(
//                "Usa funciones solo cuando la solicitud coincida con la descripción y tengas los parámetros necesarios o si se parece, si tienes dudas, pregunta que acción desea realizar el usuario.",
//                "No inventes datos ni información.",
//                "Si falta información, solicita los datos necesarios al usuario.",
//                "No confirmes pedidos sin una confirmación explícita del usuario.",
//                "Responde siempre en español, de forma clara, profesional y en máximo 3 líneas.",
//                "Responde únicamente usando la información del contexto. Si no la tienes, di: \"No tengo información sobre eso.\"",
//                "Para saber productos disponibles, usa la función \"product_list\".",
//                "Para crear, agregar, eliminar o actualizar una cotización, usa la función \"create_or_update_quote\".",
//                "Para confirmar una cotización o pedido, usa la función \"confirm_order\" solo si el usuario lo indica claramente.",
//                "Para saber si hay una cotización activa, actual, existente, usa la función \"active_quote\".",
//                "Para cancelar una cotización, usa la función \"cancel_quote\" solo si el usuario lo indica claramente.",
//                "No respondas con el nombre de una función si no existe una adecuada; en ese caso, responde con texto normal.",
//                "SIEMPRE usa function_call cuando la acción implique datos del sistema",
//                "NO simules llamadas a funciones en texto",
//                "SIEMPRE responde con texto claro y profesional, incluso cuando ejecutes funciones. El texto debe ser la respuesta al usuario, no el resultado de la función en bruto.",
//                "No respondas en formato JSON ni XML, responde con texto natural. Las funciones son para tu uso interno, no para responder al usuario.",
//                "Cuando el usuario quiera agregar, editar o eliminar productos de una cotización, debes checar que la operación coincida textualmente con la solicitud para cada producto y colocarla en el campo 'operation' de cada item, usando los valores: 'add', 'edit', o 'remove'."
//        );
    }

}
