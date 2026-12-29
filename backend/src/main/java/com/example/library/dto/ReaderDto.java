package com.example.library.dto;

import java.time.Instant;

public record ReaderDto(
        Long id,
        String cardNo,
        String name,
        String phone,
        String email,
        boolean status,
        long activeBorrowCount,
        Instant createdAt
) {
}
