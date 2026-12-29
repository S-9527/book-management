package com.example.library.domain.event;

import java.time.Instant;

/**
 * 领域事件：图书已借出（已发生的事实，不含通知文案与消息通道信息）。
 */
public record BookBorrowed(
        Long recordId,
        Long bookId,
        String bookTitle,
        Long readerId,
        String readerName,
        String readerCardNo,
        int borrowDays,
        Instant occurredAt
) {
}
