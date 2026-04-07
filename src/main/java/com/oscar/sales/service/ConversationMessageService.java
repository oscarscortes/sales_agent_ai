package com.oscar.sales.service;

import com.oscar.sales.entity.ConversationMessage;
import com.oscar.sales.repository.ConversationMessageRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ConversationMessageService {

    private final ConversationMessageRepository conversationMessageRepository;

    public ConversationMessageService(ConversationMessageRepository conversationMessageRepository) {
        this.conversationMessageRepository = conversationMessageRepository;
    }

    @Transactional(readOnly = true)
    public List<Map<String, String>> getRecentMessages(String userId) {
        List<ConversationMessage> lastMessages = this.conversationMessageRepository.findAllByUserId(userId, Pageable.ofSize(3));
        List<Map<String, String>> messages = new ArrayList<>();
        for (ConversationMessage msg : lastMessages) {
            String role = msg.getRole() != null ? msg.getRole().name().toLowerCase() : "user";
            String content = msg.getContent() != null ? msg.getContent() : "";
            messages.add(Map.of(
                    "role", role,
                    "content", content
            ));
        }
        return messages;
    }

    @Transactional
    public void saveMessage(String userId, String role, String content) {
        ConversationMessage msg = new ConversationMessage();
        msg.setUserId(userId);
        msg.setRole(ConversationMessage.Role.valueOf(role.toUpperCase()));
        msg.setContent(content);
        msg.setCreatedAt(ZonedDateTime.now(ZoneOffset.UTC));
        this.conversationMessageRepository.save(msg);
    }
}
