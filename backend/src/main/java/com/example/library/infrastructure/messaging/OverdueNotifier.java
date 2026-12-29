package com.example.library.infrastructure.messaging;

import com.example.library.domain.repository.BorrowRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OverdueNotifier {

    private final BorrowRecordRepository borrowRecordRepository;

    public void markOverdueNotified(Long recordId) {
        borrowRecordRepository.markOverdueNotified(recordId);
    }
}
