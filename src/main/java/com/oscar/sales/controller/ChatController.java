package com.oscar.sales.controller;

import com.oscar.sales.dto.ChatRequestDTO;
import com.oscar.sales.service.AiAgentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AiAgentService aiAgentService;

    public ChatController(AiAgentService aiAgentService) {
        this.aiAgentService = aiAgentService;
    }

    @PostMapping()
    public ResponseEntity<String> chat(@RequestBody ChatRequestDTO request) {
        String response = this.aiAgentService.process(request.getUserMessage(), request.getUserId());
        return ResponseEntity.ok(response);
    }

}
