package com.example.library.application.service;

import com.example.library.application.dto.command.BorrowCommand;
import com.example.library.application.dto.query.BorrowQuery;
import com.example.library.application.dto.view.BorrowRecordView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.port.EventPublisher;
import com.example.library.domain.event.LibraryEvent;
import com.example.library.domain.event.LibraryTopics;
import com.example.library.domain.exception.DomainException;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.Book;
import com.example.library.domain.model.BorrowRecord;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.domain.model.NotificationType;
import com.example.library.domain.model.PageResult;
import com.example.library.domain.model.Reader;
import com.example.library.domain.repository.BookRepository;
import com.example.library.domain.repository.BorrowRecordRepository;
import com.example.library.domain.repository.ReaderRepository;
import com.example.library.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowApplicationService {

    private static final int MAX_ACTIVE_BORROWS_PER_READER = 5;

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;

    public PageView<BorrowRecordView> page(BorrowQuery query) {
        int safePage = Math.max(query.page(), 1);
        int safeSize = Math.min(Math.max(query.size(), 1), 100);
        String keyword = query.keyword() == null ? null : query.keyword().trim();
        PageResult<BorrowRecord> result = borrowRecordRepository.search(keyword, query.status(), query.readerId(), safePage, safeSize);
        Instant now = Instant.now();
        return new PageView<>(result.getContent().stream().map(r -> toView(r, now)).toList(),
                result.getTotalElements(), result.getTotalPages(), safePage, safeSize);
    }

    public BorrowRecordView get(Long id) {
        return toView(borrowRecordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("借阅记录不存在")), Instant.now());
    }

    @Transactional
    public BorrowRecordView borrow(BorrowCommand command, String operatorUsername) {
        Book book = bookRepository.findById(command.bookId())
                .orElseThrow(() -> new NotFoundException("图书不存在"));
        Reader reader = readerRepository.findById(command.readerId())
                .orElseThrow(() -> new NotFoundException("读者不存在"));
        if (!reader.isActive()) {
            throw new DomainException("该读者已被禁用，无法借阅");
        }
        long activeCount = borrowRecordRepository.countByReaderIdAndStatus(reader.getId(), BorrowStatus.BORROWED);
        if (activeCount >= MAX_ACTIVE_BORROWS_PER_READER) {
            throw new DomainException("该读者已达到最大借阅数量（" + MAX_ACTIVE_BORROWS_PER_READER + " 本）");
        }
        if (borrowRecordRepository.existsByReaderIdAndBookIdAndStatus(reader.getId(), book.getId(), BorrowStatus.BORROWED)) {
            throw new DomainException("该读者已借阅此书且尚未归还");
        }
        Instant now = Instant.now();
        if (!bookRepository.decrementAvailableCopies(book.getId(), now)) {
            throw new DomainException("该图书库存不足，无法借阅");
        }
        BorrowRecord record = new BorrowRecord();
        record.setBookId(book.getId());
        record.setReaderId(reader.getId());
        record.setBorrowDate(now);
        record.setDueDate(now.plus(command.effectiveBorrowDays(), ChronoUnit.DAYS));
        record.setStatus(BorrowStatus.BORROWED);
        record.setOperatorId(userRepository.findByUsername(operatorUsername).map(u -> u.getId()).orElse(null));
        record.setRemark(command.remark());
        BorrowRecord saved = borrowRecordRepository.save(record);
        eventPublisher.publish(LibraryTopics.BORROW_CREATED, new LibraryEvent(
                NotificationType.BORROW,
                "图书借出通知",
                "读者「" + reader.getName() + "」（" + reader.getCardNo() + "）借阅了《" + book.getTitle()
                        + "》，借期 " + command.effectiveBorrowDays() + " 天。",
                saved.getId(),
                now
        ));
        return get(saved.getId());
    }

    @Transactional
    public BorrowRecordView returnBook(Long id) {
        BorrowRecord record = borrowRecordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("借阅记录不存在"));
        if (record.isReturned()) {
            throw new DomainException("该借阅记录已归还");
        }
        Instant now = Instant.now();
        record.setStatus(BorrowStatus.RETURNED);
        record.setReturnDate(now);
        borrowRecordRepository.update(record);
        bookRepository.incrementAvailableCopies(record.getBookId(), now);
        eventPublisher.publish(LibraryTopics.BORROW_RETURNED, new LibraryEvent(
                NotificationType.RETURN,
                "图书归还通知",
                "读者「" + record.getReaderName() + "」（" + record.getReaderCardNo() + "）已归还《"
                        + record.getBookTitle() + "》，馆藏库存已恢复。",
                record.getId(),
                now
        ));
        return get(id);
    }

    public BorrowRecordView toView(BorrowRecord record, Instant now) {
        return new BorrowRecordView(
                record.getId(), record.getBookId(), record.getBookTitle(), record.getBookIsbn(),
                record.getReaderId(), record.getReaderName(), record.getReaderCardNo(),
                record.getBorrowDate(), record.getDueDate(), record.getReturnDate(),
                record.getStatus().name(), record.isOverdue(now), record.getOperatorName(), record.getRemark()
        );
    }
}
