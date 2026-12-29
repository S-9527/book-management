package com.example.library.dto;

import java.time.Instant;

public record CategoryDto(Long id, String name, String description, long bookCount, Instant createdAt) {
}
