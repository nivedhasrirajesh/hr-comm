package com.hrcommunication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class ChatDtos {

    private ChatDtos() {
    }

    public record ChatRequest(
            @NotBlank(message = "Type a question") @Size(max = 500, message = "Use at most 500 characters")
            String question) {
    }

    /** sources lists the approved HR topics behind the answer. It is empty when there are none. */
    public record ChatResponse(String answer, List<String> sources) {
    }

    public record ChatHistoryResponse(Long id, String question, String answer, LocalDateTime createdAt) {
    }
}
