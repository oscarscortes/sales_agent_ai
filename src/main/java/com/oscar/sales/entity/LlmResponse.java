package com.oscar.sales.entity;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public class LlmResponse {

    private String text;
    private boolean functionCall;
    private String functionName;
    private Map<String, Object> arguments;

    public boolean isFunctionCall() {
        return functionCall;
    }

    public static LlmResponse fromAi(ResponseAi response) {

        LlmResponse result = new LlmResponse();

        var choice = response.getChoices().get(0);
        var message = choice.getMessage();

        // Caso 1: respuesta normal
        if (message.getFunction_call() == null) {
            result.text = message.getContent();
            result.functionCall = false;
            return result;
        }

        // Caso 2: function calling
        result.functionCall = true;
        result.functionName = message.getFunction_call().getName();

        try {
            ObjectMapper mapper = new ObjectMapper();
            result.arguments = mapper.readValue(
                    message.getFunction_call().getArguments(),
                    Map.class
            );
        } catch (Exception e) {
            throw new RuntimeException("Error parseando argumentos", e);
        }

        return result;
    }

    public static LlmResponse simpleError(String errorMessage) {
        LlmResponse response = new LlmResponse();
        response.setText(errorMessage);
        response.setFunctionCall(false);
        return response;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setFunctionCall(boolean functionCall) {
        this.functionCall = functionCall;
    }

    public String getFunctionName() {
        return functionName;
    }

    public void setFunctionName(String functionName) {
        this.functionName = functionName;
    }

    public Map<String, Object> getArguments() {
        return arguments;
    }

    public void setArguments(Map<String, Object> arguments) {
        this.arguments = arguments;
    }
}
