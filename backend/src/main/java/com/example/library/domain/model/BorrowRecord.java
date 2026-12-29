package com.example.library.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BorrowRecord {

    private Long id;
    private Long bookId;
    private String bookTitle;
    private String bookIsbn;
    private Long readerId;
    private String readerName;
    private String readerCardNo;
    private Instant borrowDate;
    private Instant dueDate;
    private Instant returnDate;
    private BorrowStatus status;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private Boolean overdueNotified;
    private Instant createdAt;

    public boolean isReturned() {
        return status == BorrowStatus.RETURNED;
    }

    public boolean isOverdue(Instant now) {
        return status == BorrowStatus.BORROWED && dueDate != null && dueDate.isBefore(now);
    }
}
