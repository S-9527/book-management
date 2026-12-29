package com.example.library.application.dto.command;

public record BorrowCommand(
        Long bookId,
        Long readerId,
        Integer borrowDays,
        String remark
) {
    public int effectiveBorrowDays() {
        return borrowDays == null ? 30 : borrowDays;
    }
}
