package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.BusinessException;
import com.example.library.common.NotFoundException;
import com.example.library.dto.BookDto;
import com.example.library.dto.BookRequest;
import com.example.library.dto.PageResponse;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.BorrowStatus;
import com.example.library.entity.Category;
import com.example.library.mapper.BookMapper;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BookService {

    private final BookMapper bookMapper;
    private final CategoryMapper categoryMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public BookService(BookMapper bookMapper, CategoryMapper categoryMapper, BorrowRecordMapper borrowRecordMapper) {
        this.bookMapper = bookMapper;
        this.categoryMapper = categoryMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    public PageResponse<BookDto> page(String keyword, Long categoryId, boolean onlyAvailable, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String normalizedKeyword = keyword == null ? null : keyword.trim();
        IPage<Book> result = bookMapper.selectBookPage(new Page<>(safePage, safeSize),
                normalizedKeyword, categoryId, onlyAvailable);
        List<BookDto> content = result.getRecords().stream().map(this::toDto).toList();
        return PageResponse.of(content, result.getTotal(), (int) result.getPages(), safePage, safeSize);
    }

    public BookDto get(Long id) {
        Book book = bookMapper.selectBookDetail(id);
        if (book == null) {
            throw new NotFoundException("图书不存在");
        }
        return toDto(book);
    }

    public List<BookDto> available(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return bookMapper.selectAvailableBooks(safeLimit).stream().map(this::toDto).toList();
    }

    @Transactional
    public BookDto create(BookRequest request) {
        String isbn = request.isbn().trim();
        if (bookMapper.selectCount(new LambdaQueryWrapper<Book>().eq(Book::getIsbn, isbn)) > 0) {
            throw new BusinessException("ISBN 已存在");
        }
        Category category = categoryMapper.selectById(request.categoryId());
        if (category == null) {
            throw new BusinessException("所选分类不存在");
        }
        Book book = new Book();
        apply(book, request, isbn);
        book.setAvailableCopies(request.totalCopies());
        bookMapper.insert(book);
        return get(book.getId());
    }

    @Transactional
    public BookDto update(Long id, BookRequest request) {
        Book existing = bookMapper.selectById(id);
        if (existing == null) {
            throw new NotFoundException("图书不存在");
        }
        String isbn = request.isbn().trim();
        if (bookMapper.selectCount(new LambdaQueryWrapper<Book>()
                .eq(Book::getIsbn, isbn)
                .ne(Book::getId, id)) > 0) {
            throw new BusinessException("ISBN 已存在");
        }
        Category category = categoryMapper.selectById(request.categoryId());
        if (category == null) {
            throw new BusinessException("所选分类不存在");
        }
        int borrowedCopies = existing.getTotalCopies() - existing.getAvailableCopies();
        if (request.totalCopies() < borrowedCopies) {
            throw new BusinessException("馆藏数量不能小于当前借出数量（" + borrowedCopies + " 本）");
        }
        int newAvailable = request.totalCopies() - borrowedCopies;
        apply(existing, request, isbn);
        existing.setAvailableCopies(newAvailable);
        existing.setUpdatedAt(Instant.now());
        bookMapper.updateById(existing);
        return get(id);
    }

    @Transactional
    public void delete(Long id) {
        Book existing = bookMapper.selectById(id);
        if (existing == null) {
            throw new NotFoundException("图书不存在");
        }
        long activeBorrows = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getBookId, id)
                .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED));
        if (activeBorrows > 0) {
            throw new BusinessException("该图书有未归还的借阅记录，无法删除");
        }
        long totalRecords = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getBookId, id));
        if (totalRecords > 0) {
            throw new BusinessException("该图书存在历史借阅记录，无法删除");
        }
        bookMapper.deleteById(id);
    }

    private void apply(Book book, BookRequest request, String isbn) {
        book.setIsbn(isbn);
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setPublisher(request.publisher());
        book.setPublishDate(request.publishDate());
        book.setCategoryId(request.categoryId());
        book.setPrice(request.price());
        book.setTotalCopies(request.totalCopies());
        book.setDescription(request.description());
        book.setCoverColor(request.coverColor() == null || request.coverColor().isBlank() ? "#2563eb" : request.coverColor());
    }

    private BookDto toDto(Book book) {
        return new BookDto(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublisher(),
                book.getPublishDate(),
                book.getCategoryId(),
                book.getCategoryName(),
                book.getPrice(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getDescription(),
                book.getCoverColor(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
