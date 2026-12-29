package com.example.library.infrastructure.messaging;

import com.example.library.application.port.EventPublisher;
import com.example.library.domain.event.LibraryEvent;
import com.example.library.domain.event.LibraryTopics;
import com.example.library.domain.model.BorrowRecord;
import com.example.library.domain.model.NotificationType;
import com.example.library.domain.repository.BorrowRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OverdueCheckTask {

    private final BorrowRecordRepository borrowRecordRepository;
    private final EventPublisher eventPublisher;

    @Scheduled(fixedDelayString = "${app.overdue-check-interval:3600000}",
            initialDelayString = "${app.overdue-check-initial-delay:60000}")
    public void checkOverdue() {
        Instant now = Instant.now();
        List<BorrowRecord> overdueRecords = borrowRecordRepository.findOverdueUnnotified(now, 500);
        if (overdueRecords.isEmpty()) {
            return;
        }
        for (BorrowRecord record : overdueRecords) {
            long overdueDays = Math.max(ChronoUnit.DAYS.between(record.getDueDate(), now), 0);
            eventPublisher.publish(LibraryTopics.BORROW_OVERDUE, new LibraryEvent(
                    NotificationType.OVERDUE,
                    "图书逾期提醒",
                    "读者「" + record.getReaderName() + "」（" + record.getReaderCardNo() + "）借阅的《"
                            + record.getBookTitle() + "》已逾期 " + overdueDays + " 天，请尽快归还。",
                    record.getId(),
                    now
            ));
            borrowRecordRepository.markOverdueNotified(record.getId());
        }
        log.info("Overdue check published {} event(s)", overdueRecords.size());
    }
}
