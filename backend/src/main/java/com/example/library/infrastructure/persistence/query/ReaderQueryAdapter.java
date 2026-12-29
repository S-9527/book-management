package com.example.library.infrastructure.persistence.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.application.dto.query.ReaderQuery;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.dto.view.ReaderView;
import com.example.library.application.port.query.ReaderQueryPort;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.domain.model.Reader;
import com.example.library.infrastructure.persistence.entity.BorrowRecordPO;
import com.example.library.infrastructure.persistence.entity.ReaderPO;
import com.example.library.infrastructure.persistence.mapper.BorrowRecordMapper;
import com.example.library.infrastructure.persistence.mapper.ReaderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReaderQueryAdapter implements ReaderQueryPort {

    private final ReaderMapper readerMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public PageView<ReaderView> search(ReaderQuery query) {
        int safePage = Math.max(query.page(), 1);
        int safeSize = Math.min(Math.max(query.size(), 1), 100);
        String keyword = query.keyword() == null ? null : query.keyword().trim();
        IPage<ReaderPO> result = readerMapper.selectReaderPage(new Page<>(safePage, safeSize), keyword);
        return new PageView<>(result.getRecords().stream().map(po -> toView(po, countActiveBorrows(po.getId()))).toList(),
                result.getTotal(), (int) result.getPages(), safePage, safeSize);
    }

    @Override
    public List<ReaderView> findAllWithActiveBorrowCount() {
        return readerMapper.selectList(new LambdaQueryWrapper<ReaderPO>()
                        .orderByAsc(ReaderPO::getId))
                .stream().map(po -> toView(po, countActiveBorrows(po.getId())))
                .toList();
    }

    @Override
    public Optional<ReaderView> findById(Long id) {
        return Optional.ofNullable(readerMapper.selectById(id))
                .map(po -> toView(po, countActiveBorrows(id)));
    }

    @Override
    public long countActiveBorrows(Long readerId) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getReaderId, readerId)
                .eq(BorrowRecordPO::getStatus, BorrowStatus.BORROWED));
    }

    @Override
    public long countBorrowRecords(Long readerId) {
        return borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecordPO>()
                .eq(BorrowRecordPO::getReaderId, readerId));
    }

    @Override
    public long countAll() {
        return readerMapper.selectCount(null);
    }

    private ReaderView toView(ReaderPO po, long activeBorrowCount) {
        return ReaderView.of(Reader.reconstitute(po.getId(), po.getCardNo(), po.getName(),
                po.getPhone(), po.getEmail(), po.getStatus(), po.getCreatedAt()), activeBorrowCount);
    }
}
