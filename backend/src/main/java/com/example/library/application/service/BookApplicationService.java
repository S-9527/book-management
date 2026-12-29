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
        Book book = new Book();
        book.changeDetails(command.isbn(), command.title(), command.author(), command.publisher(),
                command.publishDate(), command.categoryId(), command.price(), command.totalCopies(),
                command.description(), command.coverColor());
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new DomainException("ISBN 已存在");
        }
        ensureCategoryExists(book.getCategoryId());
        book.setAvailableCopies(book.getTotalCopies());
        return get(bookRepository.save(book).getId());
    }

    @Transactional
    public BookView update(Long id, BookCommand command) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("图书不存在"));
        String normalizedIsbn = command.isbn() == null ? "" : command.isbn().trim();
        if (bookRepository.existsByIsbnExcludingId(normalizedIsbn, id)) {
            throw new DomainException("ISBN 已存在");
        }
        ensureCategoryExists(command.categoryId());
        existing.changeDetails(command.isbn(), command.title(), command.author(), command.publisher(),
                command.publishDate(), command.categoryId(), command.price(), command.totalCopies(),
                command.description(), command.coverColor());
        return toView(bookRepository.update(existing));
    }

    @Transactional
    public void delete(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("图书不存在"));
        book.ensureCanDelete(borrowRecordRepository.countByBookIdAndStatus(id, BorrowStatus.BORROWED),
                borrowRecordRepository.countByBookId(id));
        bookRepository.deleteById(id);
    }

    private void ensureCategoryExists(Long categoryId) {
        if (categoryId == null || categoryRepository.findById(categoryId).isEmpty()) {
            throw new DomainException("所选分类不存在");
        }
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
