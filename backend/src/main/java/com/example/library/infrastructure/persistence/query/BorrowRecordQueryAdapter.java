package com.example.library.infrastructure.persistence.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.application.dto.query.BorrowQuery;
import com.example.library.application.dto.view.BorrowRecordView;
import com.example.library.application.dto.view.DashboardStatsView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.port.query.BorrowRecordQueryPort;
import com.example.library.domain.model.BorrowRecord;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.infrastructure.persistence.entity.BorrowRecordPO;
import com.example.library.infrastructure.persistence.mapper.BorrowRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BorrowRecordQueryAdapter implements BorrowRecordQueryPort {

    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public PageView<BorrowRecordView> search(BorrowQuery query) {
        int safePage = Math.max(query.page(), 1);
        int safeSize = Math.min(Math.max(query.size(), 1), 100);
        String keyword = query.keyword() == null ? null : query.keyword().trim();
        Instant now = Instant.now();
        IPage<BorrowRecordPO> result = borrowRecordMapper.selectRecordPage(new Page<>(safePage, safeSize),
                keyword, query.status(), query.readerId());
        return new PageView<>(result.getRecords().stream().map(po -> toView(po, now)).toList(),
                result.getTotal(), (int) result.getPages(), safePage, safeSize);
    }

    @Override
    public Optional<BorrowRecordView> findById(Long id) {
        return Optional.ofNullable(borrowRecordMapper.selectRecordDetail(id))
                .map(po -> toView(po, Instant.now()));
    }

    @Override
    public List<BorrowRecordView> findRecent(int limit) {
        Instant now = Instant.now();
        return borrowRecordMapper.selectRecent(limit).stream().map(po -> toView(po, now)).toList();
    }

    @Override
    public List<DashboardStatsView.TopBookView> findTopBorrowedBooks(int limit) {
        return borrowRecordMapper.selectTopBorrowedBooks(limit).stream()
                .map(tb -> new DashboardStatsView.TopBookView(tb.getTitle(), tb.getCount()))
                .toList();
    }

    @Override
    public List<BorrowRecordView> findOverdueUnnotified(int limit) {
        Instant now = Instant.now();
        return borrowRecordMapper.selectOverdue(now, limit).stream().map(po -> toView(po, now)).toList();
    }

    @Override
    public long countActiveBorrows() {
        return countByStatus(BorrowStatus.BORROWED);
    }

    @Override
    public long countOverdueBorrows() {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getStatus, BorrowStatus.BORROWED)
                .lt(BorrowRecordPO::getDueDate, Instant.now()));
    }

    @Override
    public long countActiveBorrowsByReader(Long readerId) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getReaderId, readerId)
                .eq(BorrowRecordPO::getStatus, BorrowStatus.BORROWED));
    }

    private long countByStatus(BorrowStatus status) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getStatus, status));
    }

    private BorrowRecordView toView(BorrowRecordPO po, Instant now) {
        return BorrowRecordView.of(BorrowRecord.reconstitute(
                po.getId(), po.getBookId(), po.getBookTitle(), po.getBookIsbn(),
                po.getReaderId(), po.getReaderName(), po.getReaderCardNo(),
                po.getBorrowDate(), po.getDueDate(), po.getReturnDate(), po.getStatus(),
                po.getOperatorId(), po.getOperatorName(), po.getRemark(),
                po.getOverdueNotified(), po.getCreatedAt()), now);
    }
}
