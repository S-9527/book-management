package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.domain.model.BorrowRecord;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.domain.model.PageResult;
import com.example.library.domain.model.TopBook;
import com.example.library.domain.repository.BorrowRecordRepository;
import com.example.library.infrastructure.persistence.entity.BorrowRecordPO;
import com.example.library.infrastructure.persistence.mapper.BorrowRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BorrowRecordRepositoryAdapter implements BorrowRecordRepository {

    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public PageResult<BorrowRecord> search(String keyword, BorrowStatus status, Long readerId, int page, int size) {
        IPage<BorrowRecordPO> result = borrowRecordMapper.selectRecordPage(new Page<>(page, size), keyword, status, readerId);
        return PageResult.of(result.getRecords().stream().map(this::toDomain).toList(),
                result.getTotal(), (int) result.getPages(), page, size);
    }

    @Override
    public Optional<BorrowRecord> findById(Long id) {
        return Optional.ofNullable(borrowRecordMapper.selectRecordDetail(id)).map(this::toDomain);
    }

    @Override
    public List<BorrowRecord> findRecent(int limit) {
        return borrowRecordMapper.selectRecent(limit).stream().map(this::toDomain).toList();
    }

    @Override
    public List<TopBook> findTopBorrowedBooks(int limit) {
        return borrowRecordMapper.selectTopBorrowedBooks(limit);
    }

    @Override
    public List<BorrowRecord> findOverdueUnnotified(Instant now, int limit) {
        return borrowRecordMapper.selectOverdue(now, limit).stream().map(this::toDomain).toList();
    }

    @Override
    public long countByStatus(BorrowStatus status) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getStatus, status));
    }

    @Override
    public long countByStatusAndDueBefore(BorrowStatus status, Instant dueBefore) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getStatus, status)
                .lt(BorrowRecordPO::getDueDate, dueBefore));
    }

    @Override
    public long countByBookIdAndStatus(Long bookId, BorrowStatus status) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getBookId, bookId)
                .eq(BorrowRecordPO::getStatus, status));
    }

    @Override
    public boolean existsByReaderIdAndBookIdAndStatus(Long readerId, Long bookId, BorrowStatus status) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getReaderId, readerId)
                .eq(BorrowRecordPO::getBookId, bookId)
                .eq(BorrowRecordPO::getStatus, status)) > 0;
    }

    @Override
    public long countByReaderIdAndStatus(Long readerId, BorrowStatus status) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getReaderId, readerId)
                .eq(BorrowRecordPO::getStatus, status));
    }

    @Override
    public long countByBookId(Long bookId) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getBookId, bookId));
    }

    @Override
    public long countByReaderId(Long readerId) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getReaderId, readerId));
    }

    @Override
    public BorrowRecord save(BorrowRecord record) {
        BorrowRecordPO po = toPO(record);
        borrowRecordMapper.insert(po);
        return findById(po.getId()).orElseThrow();
    }

    @Override
    public void update(BorrowRecord record) {
        borrowRecordMapper.updateById(toPO(record));
    }

    @Override
    public void markOverdueNotified(Long recordId) {
        borrowRecordMapper.update(null, new LambdaUpdateWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getId, recordId)
                .set(BorrowRecordPO::getOverdueNotified, true));
    }

    private BorrowRecord toDomain(BorrowRecordPO po) {
        return new BorrowRecord(po.getId(), po.getBookId(), po.getBookTitle(), po.getBookIsbn(),
                po.getReaderId(), po.getReaderName(), po.getReaderCardNo(),
                po.getBorrowDate(), po.getDueDate(), po.getReturnDate(),
                po.getStatus(), po.getOperatorId(), po.getOperatorName(), po.getRemark(),
                po.getOverdueNotified(), po.getCreatedAt());
    }

    private BorrowRecordPO toPO(BorrowRecord record) {
        BorrowRecordPO po = new BorrowRecordPO();
        po.setId(record.getId());
        po.setBookId(record.getBookId());
        po.setReaderId(record.getReaderId());
        po.setBorrowDate(record.getBorrowDate());
        po.setDueDate(record.getDueDate());
        po.setReturnDate(record.getReturnDate());
        po.setStatus(record.getStatus());
        po.setOperatorId(record.getOperatorId());
        po.setRemark(record.getRemark());
        po.setOverdueNotified(record.getOverdueNotified());
        po.setCreatedAt(record.getCreatedAt());
        return po;
    }
}
