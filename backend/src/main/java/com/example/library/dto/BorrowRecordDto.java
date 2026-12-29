package com.example.library.dto;

import java.time.Instant;

public record BorrowRecordDto(
        Long id,
        Long bookId,
        String bookTitle,
        String bookIsbn,
        Long readerId,
        String readerName,
        String readerCardNo,
        Instant borrowDate,
        Instant dueDate,
        Instant returnDate,
        String status,
        boolean overdue,
        String operatorName,
        String remark
) {
}
