package com.oscar.sales.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    private final String token;
    private final AiAgentService aiAgentService;
    private final String username;

    Logger logger = LoggerFactory.getLogger(TelegramBot.class);

    public TelegramBot(@Value("${telegram.bot.token}") String token, AiAgentService aiAgentService, @Value("${telegram.bot.username}") String username) {
        this.token = token;
        this.aiAgentService = aiAgentService;
        this.username = username;
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public void onUpdateReceived(Update update) {
        logger.debug("Received update {}", update);
        if (update.hasMessage() && update.getMessage().hasText()) {
            String userMessage = update.getMessage().getText();
            String userId = getIdentifier(update);

            logger.debug("Received user message {}", userMessage);

            String response = this.aiAgentService.process(userMessage, userId);

            sendMessage(update.getMessage().getChatId(), response);
        }
    }

    private String getIdentifier(Update update) {
        if (update.getMessage().getFrom().getUserName() != null) {
            return update.getMessage().getFrom().getUserName();
        } else {
            return String.valueOf(update.getMessage().getFrom().getId());
        }
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

}
