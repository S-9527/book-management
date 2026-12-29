package com.example.library.application.dto.view;

import lombok.Data;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BorrowRecordView {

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
    private String status;
    private boolean overdue;
    private String operatorName;
    private String remark;
}
