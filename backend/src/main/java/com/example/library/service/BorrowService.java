package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.BusinessException;
import com.example.library.common.NotFoundException;
import com.example.library.dto.BorrowRecordDto;
import com.example.library.dto.BorrowRequest;
import com.example.library.dto.PageResponse;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.BorrowStatus;
import com.example.library.entity.NotificationType;
import com.example.library.entity.Reader;
import com.example.library.entity.User;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.ReaderMapper;
import com.example.library.mapper.UserMapper;
import com.example.library.mq.LibraryEvent;
import com.example.library.mq.LibraryEventPublisher;
import com.example.library.mq.MqConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private static final int MAX_ACTIVE_BORROWS_PER_READER = 5;

    private final BorrowRecordMapper borrowRecordMapper;
    private final BookMapper bookMapper;
    private final ReaderMapper readerMapper;
    private final UserMapper userMapper;
    private final LibraryEventPublisher eventPublisher;

    public PageResponse<BorrowRecordDto> page(String keyword, BorrowStatus status, Long readerId, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String normalizedKeyword = keyword == null ? null : keyword.trim();
        IPage<BorrowRecord> result = borrowRecordMapper.selectRecordPage(new Page<>(safePage, safeSize),
                normalizedKeyword, status, readerId);
        List<BorrowRecordDto> content = result.getRecords().stream().map(this::toDto).toList();
        return PageResponse.of(content, result.getTotal(), (int) result.getPages(), safePage, safeSize);
    }

    public BorrowRecordDto get(Long id) {
        BorrowRecord record = borrowRecordMapper.selectRecordDetail(id);
        if (record == null) {
            throw new NotFoundException("借阅记录不存在");
        }
        return toDto(record);
    }

    @Transactional
    public BorrowRecordDto borrow(BorrowRequest request, String operatorUsername) {
        Book book = bookMapper.selectById(request.getBookId());
        if (book == null) {
            throw new NotFoundException("图书不存在");
        }
        Reader reader = readerMapper.selectById(request.getReaderId());
        if (reader == null) {
            throw new NotFoundException("读者不存在");
        }
        if (!Boolean.TRUE.equals(reader.getStatus())) {
            throw new BusinessException("该读者已被禁用，无法借阅");
        }
        long activeCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getReaderId, reader.getId())
                .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED));
        if (activeCount >= MAX_ACTIVE_BORROWS_PER_READER) {
            throw new BusinessException("该读者已达到最大借阅数量（" + MAX_ACTIVE_BORROWS_PER_READER + " 本）");
        }
        boolean alreadyBorrowed = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getReaderId, reader.getId())
                .eq(BorrowRecord::getBookId, book.getId())
                .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED)) > 0;
        if (alreadyBorrowed) {
            throw new BusinessException("该读者已借阅此书且尚未归还");
        }
        // 使用条件更新防止并发超借
        int updated = bookMapper.update(null, new LambdaUpdateWrapper<Book>()
                .eq(Book::getId, book.getId())
                .gt(Book::getAvailableCopies, 0)
                .setSql("available_copies = available_copies - 1")
                .set(Book::getUpdatedAt, Instant.now()));
        if (updated == 0) {
            throw new BusinessException("该图书库存不足，无法借阅");
        }
        Instant now = Instant.now();
        BorrowRecord record = new BorrowRecord();
        record.setBookId(book.getId());
        record.setReaderId(reader.getId());
        record.setBorrowDate(now);
        record.setDueDate(now.plus(request.effectiveBorrowDays(), ChronoUnit.DAYS));
        record.setStatus(BorrowStatus.BORROWED);
        record.setOperatorId(findOperatorId(operatorUsername));
        record.setRemark(request.getRemark());
        borrowRecordMapper.insert(record);
        eventPublisher.publish(MqConstants.BORROW_ROUTING_KEY, new LibraryEvent(
                NotificationType.BORROW,
                "图书借出通知",
                "读者「" + reader.getName() + "」（" + reader.getCardNo() + "）借阅了《" + book.getTitle()
                        + "》，借期 " + request.effectiveBorrowDays() + " 天。",
                record.getId(),
                now
        ));
        return get(record.getId());
    }

    @Transactional
    public BorrowRecordDto returnBook(Long id) {
        BorrowRecord record = borrowRecordMapper.selectRecordDetail(id);
        if (record == null) {
            throw new NotFoundException("借阅记录不存在");
        }
        if (record.getStatus() != BorrowStatus.BORROWED) {
            throw new BusinessException("该借阅记录已归还");
        }
        Instant now = Instant.now();
        record.setStatus(BorrowStatus.RETURNED);
        record.setReturnDate(now);
        borrowRecordMapper.updateById(record);
        bookMapper.update(null, new LambdaUpdateWrapper<Book>()
                .eq(Book::getId, record.getBookId())
                .setSql("available_copies = available_copies + 1")
                .set(Book::getUpdatedAt, now));
        eventPublisher.publish(MqConstants.RETURN_ROUTING_KEY, new LibraryEvent(
                NotificationType.RETURN,
                "图书归还通知",
                "读者「" + record.getReaderName() + "」（" + record.getReaderCardNo() + "）已归还《"
                        + record.getBookTitle() + "》，馆藏库存已恢复。",
                record.getId(),
                now
        ));
        return get(id);
    }

    private Long findOperatorId(String username) {
        if (username == null) {
            return null;
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        return user == null ? null : user.getId();
    }

    public BorrowRecordDto toDto(BorrowRecord record) {
        boolean overdue = record.getStatus() == BorrowStatus.BORROWED
                && record.getDueDate() != null
                && record.getDueDate().isBefore(Instant.now());
        return new BorrowRecordDto(
                record.getId(),
                record.getBookId(),
                record.getBookTitle(),
                record.getBookIsbn(),
                record.getReaderId(),
                record.getReaderName(),
                record.getReaderCardNo(),
                record.getBorrowDate(),
                record.getDueDate(),
                record.getReturnDate(),
                record.getStatus().name(),
                overdue,
                record.getOperatorName(),
                record.getRemark()
        );
    }
}
