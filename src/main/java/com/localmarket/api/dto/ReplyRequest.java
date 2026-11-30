package com.localmarket.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReplyRequest(
        @NotBlank(message = "Reply is required")
        @Size(max = 1000, message = "Reply must be at most 1000 characters") String reply) {
}