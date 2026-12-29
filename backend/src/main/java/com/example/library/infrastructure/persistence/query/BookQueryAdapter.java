package com.example.library.infrastructure.persistence.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.application.dto.query.BookQuery;
import com.example.library.application.dto.view.BookView;
import com.example.library.application.dto.view.NameValueView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.port.query.BookQueryPort;
import com.example.library.domain.model.Book;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.infrastructure.persistence.entity.BookPO;
import com.example.library.infrastructure.persistence.entity.BorrowRecordPO;
import com.example.library.infrastructure.persistence.mapper.BookMapper;
import com.example.library.infrastructure.persistence.mapper.BorrowRecordMapper;
import com.example.library.infrastructure.persistence.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookQueryAdapter implements BookQueryPort {

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public PageView<BookView> search(BookQuery query) {
        int safePage = Math.max(query.page(), 1);
        int safeSize = Math.min(Math.max(query.size(), 1), 100);
        String keyword = query.keyword() == null ? null : query.keyword().trim();
        IPage<BookPO> result = bookMapper.selectBookPage(new Page<>(safePage, safeSize),
                keyword, query.categoryId(), query.onlyAvailable());
        return new PageView<>(result.getRecords().stream().map(this::toView).toList(),
                result.getTotal(), (int) result.getPages(), safePage, safeSize);
    }

    @Override
    public Optional<BookView> findById(Long id) {
        return Optional.ofNullable(bookMapper.selectBookDetail(id)).map(this::toView);
    }

    @Override
    public List<BookView> findAvailable(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return bookMapper.selectAvailableBooks(safeLimit).stream().map(this::toView).toList();
    }

    @Override
    public List<NameValueView> categoryDistribution() {
        return categoryMapper.countBooksByCategory().stream()
                .map(nv -> new NameValueView(nv.getName(), nv.getValue()))
                .toList();
    }

    @Override
    public long countActiveBorrows(Long bookId) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getBookId, bookId)
                .eq(BorrowRecordPO::getStatus, BorrowStatus.BORROWED));
    }

    @Override
    public long countBorrowRecords(Long bookId) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getBookId, bookId));
    }

    private BookView toView(BookPO po) {
        return BookView.from(Book.reconstitute(
                po.getId(), po.getIsbn(), po.getTitle(), po.getAuthor(), po.getPublisher(),
                po.getPublishDate(), po.getCategoryId(), po.getCategoryName(), po.getPrice(),
                po.getTotalCopies(), po.getAvailableCopies(), po.getDescription(), po.getCoverColor(),
                po.getCreatedAt(), po.getUpdatedAt()));
    }
}
