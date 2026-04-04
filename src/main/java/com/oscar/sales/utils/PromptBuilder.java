package com.oscar.sales.utils;

import java.util.List;
import java.util.Map;

public class PromptBuilder {

    /**
     * Construye el prompt completo para el LLM con historial de conversación.
     *
     * @param userMessage mensaje actual del usuario
     * @param rules lista de reglas que el asistente debe seguir
     * @param context información adicional sobre el usuario o sesión
     * @param history lista de mensajes previos en formato {role, content}
     * @return lista de mensajes lista para enviar al LLM
     */

    public static String buildPrompt(String userMessage, List<String> rules, String context, List<Map<String, String>> history) {
        String rulesText = "";
        if (rules != null && !rules.isEmpty()) {
            rulesText = String.join("\n", rules);
        }

        String historyText = "";
        if (history != null && !history.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (Map<String, String> msg : history) {
                String role = msg.getOrDefault("role", "");
                String content = msg.getOrDefault("content", "");
                sb.append(role).append(": ").append(content).append("\n");
            }
            historyText = sb.toString();
        }

        String contextText = context != null ? context : "";

        return """
        Eres un asistente de ventas experto.

        Reglas y restricciones:
        %s

        Contexto del usuario:
        %s

        Historial de conversación:
        %s

        Pregunta:
        %s

        Respuesta:
        """.formatted(rulesText, contextText, historyText, userMessage != null ? userMessage : "");
    }

}
