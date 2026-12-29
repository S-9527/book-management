package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.domain.model.Reader;
import com.example.library.domain.repository.ReaderRepository;
import com.example.library.infrastructure.persistence.entity.ReaderPO;
import com.example.library.infrastructure.persistence.mapper.ReaderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ReaderRepositoryAdapter implements ReaderRepository {

    private final ReaderMapper readerMapper;

    @Override
    public Optional<Reader> findById(Long id) {
        return Optional.ofNullable(readerMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public Optional<Reader> findByCardNo(String cardNo) {
        return Optional.ofNullable(readerMapper.selectOne(new LambdaQueryWrapper<ReaderPO>()
                        .eq(ReaderPO::getCardNo, cardNo)))
                .map(this::toDomain);
    }

    @Override
    public Reader save(Reader reader) {
        ReaderPO po = toPO(reader);
        if (reader.getId() == null) {
            readerMapper.insert(po);
        } else {
            readerMapper.updateById(po);
        }
        return toDomain(readerMapper.selectById(po.getId()));
    }

    @Override
    public void deleteById(Long id) {
        readerMapper.deleteById(id);
    }

    private Reader toDomain(ReaderPO po) {
        return Reader.reconstitute(po.getId(), po.getCardNo(), po.getName(), po.getPhone(),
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
