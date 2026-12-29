package com.example.library.application.service;

import com.example.library.application.dto.command.BorrowCommand;
import com.example.library.application.dto.query.BorrowQuery;
import com.example.library.application.dto.view.BorrowRecordView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.port.EventPublisher;
import com.example.library.application.port.query.BorrowRecordQueryPort;
import com.example.library.domain.event.BookBorrowed;
import com.example.library.domain.event.BookReturned;
import com.example.library.domain.exception.DomainException;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.Book;
import com.example.library.domain.model.BorrowRecord;
import com.example.library.domain.model.Reader;
import com.example.library.domain.repository.BookRepository;
import com.example.library.domain.repository.BorrowRecordRepository;
import com.example.library.domain.repository.ReaderRepository;
import com.example.library.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BorrowApplicationService {

    private static final int MAX_ACTIVE_BORROWS_PER_READER = 5;

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;
    private final BorrowRecordQueryPort borrowRecordQueryPort;

    public PageView<BorrowRecordView> page(BorrowQuery query) {
        return borrowRecordQueryPort.search(query);
    }

    public BorrowRecordView get(Long id) {
        return borrowRecordQueryPort.findById(id)
                .orElseThrow(() -> new NotFoundException("借阅记录不存在"));
    }

    @Transactional
    public BorrowRecordView borrow(BorrowCommand command, String operatorUsername) {
        Book book = bookRepository.findByIdForUpdate(command.bookId())
                .orElseThrow(() -> new NotFoundException("图书不存在"));
        Reader reader = readerRepository.findById(command.readerId())
                .orElseThrow(() -> new NotFoundException("读者不存在"));
        reader.ensureCanBorrow(borrowRecordQueryPort.countActiveBorrowsByReader(reader.getId()),
                MAX_ACTIVE_BORROWS_PER_READER);
        if (!borrowRecordRepository.findUnreturnedByReaderAndBook(reader.getId(), book.getId()).isEmpty()) {
            throw new DomainException("该读者已借阅此书且尚未归还");
        }

        Instant now = Instant.now();
        int borrowDays = command.borrowDays() == null ? 30 : command.borrowDays();
        BorrowRecord record = BorrowRecord.create(book.getId(), reader.getId(), now, borrowDays,
                userRepository.findByUsername(operatorUsername).map(u -> u.getId()).orElse(null),
                command.remark());
        book.borrowOne(now);
        bookRepository.save(book);
        BorrowRecord saved = borrowRecordRepository.save(record);

        eventPublisher.publish("borrow.created",
                new BookBorrowed(saved.getId(), book.getId(), book.getTitle(),
                        reader.getId(), reader.getName(), reader.getCardNo(), borrowDays, now));
        return get(saved.getId());
    }

    @Transactional
    public BorrowRecordView returnBook(Long id) {
        BorrowRecord record = borrowRecordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("借阅记录不存在"));
        Instant now = Instant.now();
        record.markReturned(now);
        borrowRecordRepository.save(record);
        Book book = bookRepository.findByIdForUpdate(record.getBookId())
                .orElseThrow(() -> new NotFoundException("图书不存在"));
        book.returnOne(now);
        bookRepository.save(book);

        eventPublisher.publish("borrow.returned",
                new BookReturned(record.getId(), book.getId(), book.getTitle(),
                        record.getReaderId(), record.getReaderName(), record.getReaderCardNo(), now));
        return get(id);
    }
}
