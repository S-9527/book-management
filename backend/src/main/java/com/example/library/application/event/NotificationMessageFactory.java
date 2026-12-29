package com.example.library.application.event;

import com.example.library.domain.event.BookBorrowed;
import com.example.library.domain.event.BookOverdue;
import com.example.library.domain.event.BookReturned;
import com.example.library.domain.model.Notification;
import com.example.library.domain.model.NotificationType;

/**
 * 应用层负责把领域事实组装成面向用户的通知文案。
 */
public final class NotificationMessageFactory {

    private NotificationMessageFactory() {
    }

    public static Notification from(BookBorrowed event) {
        return Notification.create(NotificationType.BORROW, "图书借出通知",
                "读者「" + event.readerName() + "」（" + event.readerCardNo() + "）借阅了《"
                        + event.bookTitle() + "》，借期 " + event.borrowDays() + " 天。",
                event.recordId());
    }

    public static Notification from(BookReturned event) {
        return Notification.create(NotificationType.RETURN, "图书归还通知",
                "读者「" + event.readerName() + "」（" + event.readerCardNo() + "）已归还《"
                        + event.bookTitle() + "》，馆藏库存已恢复。",
                event.recordId());
    }

    public static Notification from(BookOverdue event) {
        return Notification.create(NotificationType.OVERDUE, "图书逾期提醒",
                "读者「" + event.readerName() + "」（" + event.readerCardNo() + "）借阅的《"
                        + event.bookTitle() + "》已逾期 " + event.overdueDays() + " 天，请尽快归还。",
                event.recordId());
    }
}
