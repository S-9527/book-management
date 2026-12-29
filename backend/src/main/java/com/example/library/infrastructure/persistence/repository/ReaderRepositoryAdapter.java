package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.domain.model.PageResult;
import com.example.library.domain.model.Reader;
import com.example.library.domain.repository.ReaderRepository;
import com.example.library.infrastructure.persistence.entity.ReaderPO;
import com.example.library.infrastructure.persistence.mapper.ReaderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ReaderRepositoryAdapter implements ReaderRepository {

    private final ReaderMapper readerMapper;

    @Override
    public PageResult<Reader> search(String keyword, int page, int size) {
        IPage<ReaderPO> result = readerMapper.selectReaderPage(new Page<>(page, size), keyword);
        return PageResult.of(result.getRecords().stream().map(this::toDomain).toList(),
                result.getTotal(), (int) result.getPages(), page, size);
    }

    @Override
    public List<Reader> findAllOrderById() {
        return readerMapper.selectList(new LambdaQueryWrapper<ReaderPO>()
                        .orderByAsc(ReaderPO::getId))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Reader> findById(Long id) {
        return Optional.ofNullable(readerMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public boolean existsByCardNo(String cardNo) {
        return readerMapper.selectCount(new LambdaQueryWrapper<ReaderPO>().eq(ReaderPO::getCardNo, cardNo)) > 0;
    }

    @Override
    public boolean existsByCardNoExcludingId(String cardNo, Long id) {
        return readerMapper.selectCount(new LambdaQueryWrapper<ReaderPO>()
                .eq(ReaderPO::getCardNo, cardNo)
                .ne(ReaderPO::getId, id)) > 0;
    }

    @Override
    public Reader save(Reader reader) {
        ReaderPO po = toPO(reader);
        readerMapper.insert(po);
        return findById(po.getId()).orElseThrow();
    }

    @Override
    public Reader update(Reader reader) {
        readerMapper.updateById(toPO(reader));
        return findById(reader.getId()).orElseThrow();
    }

    @Override
    public void deleteById(Long id) {
        readerMapper.deleteById(id);
    }

    @Override
    public long countAll() {
        return readerMapper.selectCount(null);
    }

    private Reader toDomain(ReaderPO po) {
        return new Reader(po.getId(), po.getCardNo(), po.getName(), po.getPhone(),
                po.getEmail(), po.getStatus(), po.getCreatedAt());
    }

    private ReaderPO toPO(Reader reader) {
        ReaderPO po = new ReaderPO();
        po.setId(reader.getId());
        po.setCardNo(reader.getCardNo());
        po.setName(reader.getName());
        po.setPhone(reader.getPhone());
        po.setEmail(reader.getEmail());
        po.setStatus(reader.getStatus());
        po.setCreatedAt(reader.getCreatedAt());
        return po;
    }
}
