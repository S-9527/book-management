package com.example.library.infrastructure.messaging;

import com.example.library.application.port.EventPublisher;
import com.example.library.application.port.query.BorrowRecordQueryPort;
import com.example.library.domain.event.BookOverdue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class OverdueCheckTask {

    private final BorrowRecordQueryPort borrowRecordQueryPort;
    private final EventPublisher eventPublisher;
    private final OverdueNotifier overdueNotifier;

    @Scheduled(fixedDelayString = "${app.overdue-check-interval:3600000}",
            initialDelayString = "${app.overdue-check-initial-delay:60000}")
    public void checkOverdue() {
        Instant now = Instant.now();
        var overdueRecords = borrowRecordQueryPort.findOverdueUnnotified(500);
        if (overdueRecords.isEmpty()) {
            return;
        }
        for (var record : overdueRecords) {
            long overdueDays = Math.max(
                    (now.getEpochSecond() - record.getDueDate().getEpochSecond()) / 86400, 0);
            eventPublisher.publish(MqConstants.BORROW_OVERDUE, new BookOverdue(
                    record.getId(), record.getBookId(), record.getBookTitle(),
                    record.getReaderId(), record.getReaderName(), record.getReaderCardNo(),
                    overdueDays, now));
            overdueNotifier.markOverdueNotified(record.getId());
        }
        log.info("Overdue check published {} event(s)", overdueRecords.size());
    }
}
