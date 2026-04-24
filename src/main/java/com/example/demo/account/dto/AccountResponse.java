package com.example.demo.account.dto;

import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String name,
        String phoneNr,
        LocalDateTime createdDtime,
        LocalDateTime modifiedDtime
) {
}
