package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.dto.BorrowRecordDto;
import com.example.library.dto.DashboardStats;
import com.example.library.dto.NameValue;
import com.example.library.dto.TopBook;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.BorrowStatus;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.CategoryMapper;
import com.example.library.mapper.ReaderMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class DashboardService {

    private final BookMapper bookMapper;
    private final ReaderMapper readerMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final CategoryMapper categoryMapper;
    private final BorrowService borrowService;

    public DashboardService(BookMapper bookMapper, ReaderMapper readerMapper,
                            BorrowRecordMapper borrowRecordMapper, CategoryMapper categoryMapper,
                            BorrowService borrowService) {
        this.bookMapper = bookMapper;
        this.readerMapper = readerMapper;
        this.borrowRecordMapper = borrowRecordMapper;
        this.categoryMapper = categoryMapper;
        this.borrowService = borrowService;
    }

    public DashboardStats stats() {
        List<Book> books = bookMapper.selectList(new LambdaQueryWrapper<Book>()
                .select(Book::getId, Book::getTotalCopies, Book::getAvailableCopies));
        long totalTitles = books.size();
        long totalCopies = books.stream().mapToLong(b -> b.getTotalCopies() == null ? 0 : b.getTotalCopies()).sum();
        long availableCopies = books.stream().mapToLong(b -> b.getAvailableCopies() == null ? 0 : b.getAvailableCopies()).sum();
        long totalReaders = readerMapper.selectCount(null);
        long activeBorrows = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED));
        long overdueBorrows = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED)
                .lt(BorrowRecord::getDueDate, Instant.now()));
        List<NameValue> categoryDistribution = categoryMapper.countBooksByCategory();
        List<TopBook> topBooks = borrowRecordMapper.selectTopBorrowedBooks(8);
        List<BorrowRecordDto> recentRecords = borrowRecordMapper.selectRecent(8).stream()
                .map(borrowService::toDto)
                .toList();
        return new DashboardStats(totalTitles, totalCopies, availableCopies, totalReaders,
                activeBorrows, overdueBorrows, categoryDistribution, topBooks, recentRecords);
    }
}
