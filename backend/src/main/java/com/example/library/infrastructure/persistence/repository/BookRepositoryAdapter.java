package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.domain.model.Book;
import com.example.library.domain.model.NameValue;
import com.example.library.domain.model.PageResult;
import com.example.library.domain.repository.BookRepository;
import com.example.library.infrastructure.persistence.entity.BookPO;
import com.example.library.infrastructure.persistence.mapper.BookMapper;
import com.example.library.infrastructure.persistence.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BookRepositoryAdapter implements BookRepository {

    private final BookMapper bookMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public PageResult<Book> search(String keyword, Long categoryId, boolean onlyAvailable, int page, int size) {
        IPage<BookPO> result = bookMapper.selectBookPage(new Page<>(page, size), keyword, categoryId, onlyAvailable);
        return PageResult.of(result.getRecords().stream().map(this::toDomain).toList(),
                result.getTotal(), (int) result.getPages(), page, size);
    }

    @Override
    public List<Book> findAvailable(int limit) {
        return bookMapper.selectAvailableBooks(limit).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(bookMapper.selectBookDetail(id)).map(this::toDomain);
    }

    @Override
    public boolean existsByIsbn(String isbn) {
        return bookMapper.selectCount(new LambdaQueryWrapper<BookPO>().eq(BookPO::getIsbn, isbn)) > 0;
    }

    @Override
    public boolean existsByIsbnExcludingId(String isbn, Long id) {
        return bookMapper.selectCount(new LambdaQueryWrapper<BookPO>()
                .eq(BookPO::getIsbn, isbn)
                .ne(BookPO::getId, id)) > 0;
    }

    @Override
    public long countByCategoryId(Long categoryId) {
        return bookMapper.selectCount(new LambdaQueryWrapper<BookPO>().eq(BookPO::getCategoryId, categoryId));
    }

    @Override
    public Book save(Book book) {
        BookPO po = toPO(book);
        bookMapper.insert(po);
        return findById(po.getId()).orElseThrow();
    }

    @Override
    public Book update(Book book) {
        bookMapper.updateById(toPO(book));
        return findById(book.getId()).orElseThrow();
    }

    @Override
    public void deleteById(Long id) {
        bookMapper.deleteById(id);
    }

    @Override
    public boolean decrementAvailableCopies(Long bookId, Instant updatedAt) {
        int updated = bookMapper.update(null, new LambdaUpdateWrapper<BookPO>()
                .eq(BookPO::getId, bookId)
                .gt(BookPO::getAvailableCopies, 0)
                .setSql("available_copies = available_copies - 1")
                .set(BookPO::getUpdatedAt, updatedAt));
        return updated > 0;
    }

    @Override
    public void incrementAvailableCopies(Long bookId, Instant updatedAt) {
        bookMapper.update(null, new LambdaUpdateWrapper<BookPO>()
                .eq(BookPO::getId, bookId)
                .setSql("available_copies = available_copies + 1")
                .set(BookPO::getUpdatedAt, updatedAt));
    }

    @Override
    public List<NameValue> countBooksByCategory() {
        return categoryMapper.countBooksByCategory();
    }

    @Override
    public List<Book> findAllForStats() {
        return bookMapper.selectList(new LambdaQueryWrapper<BookPO>()
                        .select(BookPO::getId, BookPO::getTotalCopies, BookPO::getAvailableCopies))
                .stream().map(this::toDomain).toList();
    }

    private Book toDomain(BookPO po) {
        return new Book(po.getId(), po.getIsbn(), po.getTitle(), po.getAuthor(), po.getPublisher(),
                po.getPublishDate(), po.getCategoryId(), po.getCategoryName(), po.getPrice(),
                po.getTotalCopies(), po.getAvailableCopies(), po.getDescription(), po.getCoverColor(),
                po.getCreatedAt(), po.getUpdatedAt());
    }

    private BookPO toPO(Book book) {
        BookPO po = new BookPO();
        po.setId(book.getId());
        po.setIsbn(book.getIsbn());
        po.setTitle(book.getTitle());
        po.setAuthor(book.getAuthor());
        po.setPublisher(book.getPublisher());
        po.setPublishDate(book.getPublishDate());
        po.setCategoryId(book.getCategoryId());
        po.setPrice(book.getPrice());
        po.setTotalCopies(book.getTotalCopies());
        po.setAvailableCopies(book.getAvailableCopies());
        po.setDescription(book.getDescription());
        po.setCoverColor(book.getCoverColor());
        po.setCreatedAt(book.getCreatedAt());
        po.setUpdatedAt(book.getUpdatedAt());
        return po;
    }
}
