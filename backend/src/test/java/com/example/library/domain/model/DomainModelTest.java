package com.example.library.domain.model;

import com.example.library.domain.event.BookBorrowed;
import com.example.library.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainModelTest {

    @Test
    void bookEnforcesDetailsAndStockInvariants() {
        Book book = Book.create(" 9787115428028 ", " Java 核心技术 ", "Cay S. Horstmann", "人民邮电",
                null, 2L, new BigDecimal("119.00"), 3, "经典", null);
        assertThat(book.getIsbn()).isEqualTo("9787115428028");
        assertThat(book.getTitle()).isEqualTo("Java 核心技术");
        assertThat(book.getCoverColor()).isEqualTo(Book.DEFAULT_COVER_COLOR);
        assertThat(book.isAvailable()).isTrue();
        assertThat(book.borrowedCopies()).isZero();

        Instant now = Instant.now();
        book.borrowOne(now);
        assertThat(book.getAvailableCopies()).isEqualTo(2);
        assertThat(book.borrowedCopies()).isEqualTo(1);
        assertThat(book.getUpdatedAt()).isEqualTo(now);

        assertThatThrownBy(() -> book.changeDetails(book.getIsbn(), "新书名", "作者", null,
                null, 2L, BigDecimal.ONE, 0, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("馆藏数量不能小于当前借出数量");

        book.returnOne(now);
        assertThat(book.getAvailableCopies()).isEqualTo(3);
    }

    @Test
    void bookRejectsEmptyDetailsAndBorrowWhenNoStock() {
        assertThatThrownBy(() -> Book.create("", "书名", "作者", null, null,
                1L, BigDecimal.ONE, 1, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("ISBN 不能为空");

        Book book = Book.create("9780000000001", "无库存书", "作者", null, null,
                1L, BigDecimal.ONE, 1, null, null);
        Instant now = Instant.now();
        book.borrowOne(now);
        assertThat(book.isAvailable()).isFalse();
        assertThatThrownBy(() -> book.borrowOne(Instant.now()))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("库存不足");
    }

    @Test
    void borrowRecordManagesLifecycleAndOverdue() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        BorrowRecord record = BorrowRecord.create(10L, 20L, now, 7, 1L, "备注");
        assertThat(record.getDueDate()).isEqualTo(now.plusSeconds(7 * 86400L));
        assertThat(record.getStatus()).isEqualTo(BorrowStatus.BORROWED);
        assertThat(record.isOverdue(now.plusSeconds(6 * 86400L))).isFalse();
        assertThat(record.overdueDays(now.plusSeconds(9 * 86400L))).isEqualTo(2);

        record.markReturned(now.plusSeconds(8 * 86400L));
        assertThat(record.isReturned()).isTrue();
        assertThat(record.isOverdue(now.plusSeconds(30 * 86400L))).isFalse();
        assertThatThrownBy(() -> record.markReturned(now))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("已归还");
    }

    @Test
    void readerAndUserGuardBusinessRules() {
        Reader reader = Reader.create(" R20260001 ", " 张伟 ", "13800138000", "a@b.com", true);
        assertThat(reader.getCardNo()).isEqualTo("R20260001");
        reader.ensureCanBorrow(0, 5);
        assertThatThrownBy(() -> reader.ensureCanBorrow(5, 5))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("最大借阅数量");
        Reader disabled = Reader.create("R20260002", "李娜", null, null, false);
        assertThatThrownBy(() -> disabled.ensureCanBorrow(0, 5))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("已被禁用");
        assertThatThrownBy(() -> reader.ensureCanDelete(1, 2))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("未归还");
        reader.ensureCanDelete(0, 0);

        User user = User.reconstitute(1L, "admin", "hash", "管理员", Role.ADMIN, true, Instant.now());
        user.ensureCanLogin(true);
        assertThatThrownBy(() -> user.ensureCanLogin(false))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("用户名或密码错误");
    }

    @Test
    void categoryAndNotificationEncapsulateBehavior() {
        Category category = Category.create(" 文学 ", "小说散文");
        assertThat(category.getName()).isEqualTo("文学");
        category.ensureCanDelete(0);
        assertThatThrownBy(() -> category.ensureCanDelete(3))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("3 本图书");

        Notification notification = Notification.create(NotificationType.BORROW, "借出通知", "内容", 42L);
        assertThat(notification.isUnread()).isTrue();
        assertThat(notification.getRefId()).isEqualTo(42L);
        notification.markRead();
        assertThat(notification.isUnread()).isFalse();
    }
}
