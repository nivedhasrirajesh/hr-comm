package com.hrcommunication.controller;

import com.hrcommunication.ai.AssistantService;
import com.hrcommunication.dto.ChatDtos.ChatHistoryResponse;
import com.hrcommunication.dto.ChatDtos.ChatRequest;
import com.hrcommunication.dto.ChatDtos.ChatResponse;
import com.hrcommunication.security.CurrentUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "AI assistant")
@RestController
@RequestMapping("/api/ai/chat")
@RequiredArgsConstructor
public class AiController {

    private final AssistantService assistantService;

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request, @AuthenticationPrincipal CurrentUser user) {
        return assistantService.ask(request.question(), user.id());
    }

    @GetMapping
    public List<ChatHistoryResponse> history(@AuthenticationPrincipal CurrentUser user) {
        return assistantService.findHistory(user.id());
    }
}
