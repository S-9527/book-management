package com.example.library.application.service;

import com.example.library.application.dto.command.BookCommand;
import com.example.library.application.dto.query.BookQuery;
import com.example.library.application.dto.view.BookView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.port.query.BookQueryPort;
import com.example.library.domain.exception.DomainException;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.Book;
import com.example.library.domain.repository.BookRepository;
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
    private final BookQueryPort bookQueryPort;

    public PageView<BookView> page(BookQuery query) {
        return bookQueryPort.search(query);
    }

    public BookView get(Long id) {
        return bookQueryPort.findById(id)
                .orElseThrow(() -> new NotFoundException("图书不存在"));
    }

    public List<BookView> available(int limit) {
        return bookQueryPort.findAvailable(limit);
    }

    @Transactional
    public BookView create(BookCommand command) {
        Book book = Book.create(command.isbn(), command.title(), command.author(), command.publisher(),
                command.publishDate(), command.categoryId(), command.price(), command.totalCopies(),
                command.description(), command.coverColor());
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new DomainException("ISBN 已存在");
        }
        if (categoryRepository.findById(book.getCategoryId()).isEmpty()) {
            throw new DomainException("所选分类不存在");
        }
        return BookView.from(bookRepository.save(book));
    }

    @Transactional
    public BookView update(Long id, BookCommand command) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("图书不存在"));
        String normalizedIsbn = command.isbn() == null ? "" : command.isbn().trim();
        bookRepository.findByIsbn(normalizedIsbn)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DomainException("ISBN 已存在");
                });
        if (categoryRepository.findById(command.categoryId()).isEmpty()) {
            throw new DomainException("所选分类不存在");
        }
        existing.changeDetails(command.isbn(), command.title(), command.author(), command.publisher(),
                command.publishDate(), command.categoryId(), command.price(), command.totalCopies(),
                command.description(), command.coverColor());
        return BookView.from(bookRepository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("图书不存在"));
        book.ensureCanDelete(bookQueryPort.countActiveBorrows(id), bookQueryPort.countBorrowRecords(id));
        bookRepository.deleteById(id);
    }
}
