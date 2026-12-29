package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.domain.model.Book;
import com.example.library.domain.repository.BookRepository;
import com.example.library.infrastructure.persistence.entity.BookPO;
import com.example.library.infrastructure.persistence.mapper.BookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BookRepositoryAdapter implements BookRepository {

    private final BookMapper bookMapper;

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(bookMapper.selectBookDetail(id)).map(this::toDomain);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(bookMapper.selectOne(new LambdaQueryWrapper<BookPO>()
                        .eq(BookPO::getIsbn, isbn)))
                .map(this::toDomain);
    }

    @Override
    public Optional<Book> findByIdForUpdate(Long id) {
        return Optional.ofNullable(bookMapper.selectForUpdate(id)).map(this::toDomain);
    }

    @Override
    public Book save(Book book) {
        BookPO po = toPO(book);
        if (book.getId() == null) {
            bookMapper.insert(po);
        } else {
            bookMapper.updateById(po);
        }
        return findById(po.getId()).orElseThrow();
    }

    @Override
    public void deleteById(Long id) {
        bookMapper.deleteById(id);
    }

    private Book toDomain(BookPO po) {
        return Book.reconstitute(po.getId(), po.getIsbn(), po.getTitle(), po.getAuthor(), po.getPublisher(),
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
