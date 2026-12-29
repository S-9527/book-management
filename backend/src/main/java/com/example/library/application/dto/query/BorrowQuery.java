package com.example.library.application.dto.query;

import com.example.library.domain.model.BorrowStatus;

public record BorrowQuery(String keyword, BorrowStatus status, Long readerId, int page, int size) {
}
