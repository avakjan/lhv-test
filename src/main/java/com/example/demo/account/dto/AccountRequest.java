package com.example.demo.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AccountRequest(
        @NotBlank(message = "name must not be empty")
        String name,
        @Pattern(
                regexp = "^\\+?[1-9]\\d{6,14}$",
                message = "phoneNr must be in a valid format"
        )
        String phoneNr
) {
}
