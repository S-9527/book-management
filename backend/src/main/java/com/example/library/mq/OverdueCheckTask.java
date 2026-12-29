package com.example.library.mq;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.NotificationType;
import com.example.library.mapper.BorrowRecordMapper;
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

    private final BorrowRecordMapper borrowRecordMapper;
    private final LibraryEventPublisher eventPublisher;

    /**
     * 定时检查逾期未还的借阅记录，并通过 RabbitMQ 发布逾期事件。
     */
    @Scheduled(fixedDelayString = "${app.overdue-check-interval:3600000}", initialDelayString = "${app.overdue-check-initial-delay:60000}")
    public void checkOverdue() {
        Instant now = Instant.now();
        List<BorrowRecord> overdueRecords = borrowRecordMapper.selectOverdue(now, 500);
        if (overdueRecords.isEmpty()) {
            return;
        }
        for (BorrowRecord record : overdueRecords) {
            long overdueDays = Math.max(ChronoUnit.DAYS.between(record.getDueDate(), now), 0);
            eventPublisher.publish(MqConstants.OVERDUE_ROUTING_KEY, new LibraryEvent(
                    NotificationType.OVERDUE,
                    "图书逾期提醒",
                    "读者「" + record.getReaderName() + "」（" + record.getReaderCardNo() + "）借阅的《"
                            + record.getBookTitle() + "》已逾期 " + overdueDays + " 天，请尽快归还。",
                    record.getId(),
                    now
            ));
            borrowRecordMapper.update(null, new LambdaUpdateWrapper<BorrowRecord>()
                    .eq(BorrowRecord::getId, record.getId())
                    .set(BorrowRecord::getOverdueNotified, true));
        }
        log.info("Overdue check published {} event(s)", overdueRecords.size());
    }
}
