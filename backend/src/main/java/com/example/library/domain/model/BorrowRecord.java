package com.example.library.domain.model;

import com.example.library.domain.exception.DomainException;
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
}
