package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.library.domain.model.BorrowRecord;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.domain.repository.BorrowRecordRepository;
import com.example.library.infrastructure.persistence.entity.BorrowRecordPO;
import com.example.library.infrastructure.persistence.mapper.BorrowRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BorrowRecordRepositoryAdapter implements BorrowRecordRepository {

    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public Optional<BorrowRecord> findById(Long id) {
        return Optional.ofNullable(borrowRecordMapper.selectRecordDetail(id)).map(this::toDomain);
    }

    @Override
    public List<BorrowRecord> findUnreturnedByReaderAndBook(Long readerId, Long bookId) {
        return borrowRecordMapper.selectList(new LambdaQueryWrapper<BorrowRecordPO>()
                        .eq(BorrowRecordPO::getReaderId, readerId)
                        .eq(BorrowRecordPO::getBookId, bookId)
                        .eq(BorrowRecordPO::getStatus, BorrowStatus.BORROWED))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public BorrowRecord save(BorrowRecord record) {
        BorrowRecordPO po = toPO(record);
        if (record.getId() == null) {
            borrowRecordMapper.insert(po);
        } else {
            borrowRecordMapper.updateById(po);
        }
        return findById(po.getId()).orElseThrow();
    }

    @Override
    public void markOverdueNotified(Long recordId) {
        borrowRecordMapper.update(null, new LambdaUpdateWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getId, recordId)
                .set(BorrowRecordPO::getOverdueNotified, true));
    }

    private BorrowRecord toDomain(BorrowRecordPO po) {
        return BorrowRecord.reconstitute(po.getId(), po.getBookId(), po.getBookTitle(), po.getBookIsbn(),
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
