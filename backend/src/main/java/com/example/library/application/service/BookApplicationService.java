package com.example.library.application.service;

import com.example.library.application.dto.command.BookCommand;
import com.example.library.application.dto.query.BookQuery;
import com.example.library.application.dto.view.BookView;
import com.example.library.application.dto.view.PageView;
import com.example.library.domain.exception.DomainException;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.Book;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.domain.model.PageResult;
import com.example.library.domain.repository.BookRepository;
import com.example.library.domain.repository.BorrowRecordRepository;
import com.example.library.domain.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookApplicationService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    public PageView<BookView> page(BookQuery query) {
        int safePage = Math.max(query.page(), 1);
        int safeSize = Math.min(Math.max(query.size(), 1), 100);
        String keyword = query.keyword() == null ? null : query.keyword().trim();
        PageResult<Book> result = bookRepository.search(keyword, query.categoryId(), query.onlyAvailable(), safePage, safeSize);
        return new PageView<>(result.getContent().stream().map(this::toView).toList(),
                result.getTotalElements(), result.getTotalPages(), safePage, safeSize);
    }

    public BookView get(Long id) {
        return toView(bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("图书不存在")));
    }

    public List<BookView> available(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return bookRepository.findAvailable(safeLimit).stream().map(this::toView).toList();
    }

    @Transactional
    public BookView create(BookCommand command) {
        String isbn = command.isbn().trim();
        if (bookRepository.existsByIsbn(isbn)) {
            throw new DomainException("ISBN 已存在");
        }
        ensureCategoryExists(command.categoryId());
        Book book = new Book();
        apply(book, command, isbn);
        book.setAvailableCopies(command.totalCopies());
        return get(bookRepository.save(book).getId());
    }

    @Transactional
    public BookView update(Long id, BookCommand command) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("图书不存在"));
        String isbn = command.isbn().trim();
        if (bookRepository.existsByIsbnExcludingId(isbn, id)) {
            throw new DomainException("ISBN 已存在");
        }
        ensureCategoryExists(command.categoryId());
        int borrowedCopies = existing.getTotalCopies() - existing.getAvailableCopies();
        if (command.totalCopies() < borrowedCopies) {
            throw new DomainException("馆藏数量不能小于当前借出数量（" + borrowedCopies + " 本）");
        }
        apply(existing, command, isbn);
        existing.setAvailableCopies(command.totalCopies() - borrowedCopies);
        existing.setUpdatedAt(Instant.now());
        return toView(bookRepository.update(existing));
    }

    @Transactional
    public void delete(Long id) {
        bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("图书不存在"));
        if (borrowRecordRepository.countByBookIdAndStatus(id, BorrowStatus.BORROWED) > 0) {
            throw new DomainException("该图书有未归还的借阅记录，无法删除");
        }
        if (borrowRecordRepository.countByBookId(id) > 0) {
            throw new DomainException("该图书存在历史借阅记录，无法删除");
        }
        bookRepository.deleteById(id);
    }

    private void ensureCategoryExists(Long categoryId) {
        if (categoryRepository.findById(categoryId).isEmpty()) {
            throw new DomainException("所选分类不存在");
        }
    }

    private void apply(Book book, BookCommand command, String isbn) {
        book.setIsbn(isbn);
        book.setTitle(command.title().trim());
        book.setAuthor(command.author().trim());
        book.setPublisher(command.publisher());
        book.setPublishDate(command.publishDate());
        book.setCategoryId(command.categoryId());
        book.setPrice(command.price());
        book.setTotalCopies(command.totalCopies());
        book.setDescription(command.description());
        book.setCoverColor(command.coverColor() == null || command.coverColor().isBlank() ? "#2563eb" : command.coverColor());
    }

    private BookView toView(Book book) {
        return new BookView(
                book.getId(), book.getIsbn(), book.getTitle(), book.getAuthor(), book.getPublisher(),
                book.getPublishDate(), book.getCategoryId(), book.getCategoryName(), book.getPrice(),
                book.getTotalCopies(), book.getAvailableCopies(), book.getDescription(), book.getCoverColor(),
                book.getCreatedAt(), book.getUpdatedAt()
        );
    }
}
