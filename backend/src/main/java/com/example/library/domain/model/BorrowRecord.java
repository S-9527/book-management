package com.example.library.domain.model;

import com.example.library.domain.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Setter(lombok.AccessLevel.PRIVATE)
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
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

    public static BorrowRecord create(Long bookId, Long readerId, Instant now, int borrowDays,
                                      Long operatorId, String remark) {
        if (bookId == null || readerId == null) {
            throw new DomainException("请选择图书和读者");
        }
        if (borrowDays < 1 || borrowDays > 180) {
            throw new DomainException("借阅天数须在 1 到 180 天之间");
        }
        BorrowRecord record = new BorrowRecord();
        record.setBookId(bookId);
        record.setReaderId(readerId);
        record.setBorrowDate(now);
        record.setDueDate(now.plusSeconds(borrowDays * 86400L));
        record.setStatus(BorrowStatus.BORROWED);
        record.setOperatorId(operatorId);
        record.setRemark(remark);
        record.setOverdueNotified(false);
        return record;
    }

    public void markReturned(Instant now) {
        if (isReturned()) {
            throw new DomainException("该借阅记录已归还");
        }
        this.status = BorrowStatus.RETURNED;
        this.returnDate = now;
    }

    public boolean isReturned() {
        return status == BorrowStatus.RETURNED;
    }

    public boolean isOverdue(Instant now) {
        return status == BorrowStatus.BORROWED && dueDate != null && dueDate.isBefore(now);
    }

    public long overdueDays(Instant now) {
        if (!isOverdue(now)) {
            return 0;
        }
        return Math.max((now.getEpochSecond() - dueDate.getEpochSecond()) / 86400, 0);
    }

    public boolean canNotifyOverdue() {
        return overdueNotified == null || !overdueNotified;
    }

    public static BorrowRecord reconstitute(Long id, Long bookId, String bookTitle, String bookIsbn, Long readerId, String readerName, String readerCardNo, java.time.Instant borrowDate, java.time.Instant dueDate, java.time.Instant returnDate, BorrowStatus status, Long operatorId, String operatorName, String remark, Boolean overdueNotified, java.time.Instant createdAt) {
        BorrowRecord o = new BorrowRecord();
        o.id = id;
        o.bookId = bookId;
        o.bookTitle = bookTitle;
        o.bookIsbn = bookIsbn;
        o.readerId = readerId;
        o.readerName = readerName;
        o.readerCardNo = readerCardNo;
        o.borrowDate = borrowDate;
        o.dueDate = dueDate;
        o.returnDate = returnDate;
        o.status = status;
        o.operatorId = operatorId;
        o.operatorName = operatorName;
        o.remark = remark;
        o.overdueNotified = overdueNotified;
        o.createdAt = createdAt;
        return o;
    }
}
