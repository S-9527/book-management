package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.BusinessException;
import com.example.library.common.NotFoundException;
import com.example.library.dto.PageResponse;
import com.example.library.dto.ReaderDto;
import com.example.library.dto.ReaderRequest;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.BorrowStatus;
import com.example.library.entity.Reader;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.mapper.ReaderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReaderService {

    private final ReaderMapper readerMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public ReaderService(ReaderMapper readerMapper, BorrowRecordMapper borrowRecordMapper) {
        this.readerMapper = readerMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    public PageResponse<ReaderDto> page(String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String normalizedKeyword = keyword == null ? null : keyword.trim();
        IPage<Reader> result = readerMapper.selectReaderPage(new Page<>(safePage, safeSize), normalizedKeyword);
        List<ReaderDto> content = result.getRecords().stream().map(this::toDto).toList();
        return PageResponse.of(content, result.getTotal(), (int) result.getPages(), safePage, safeSize);
    }

    public List<ReaderDto> listAll() {
        return readerMapper.selectList(new LambdaQueryWrapper<Reader>()
                        .orderByAsc(Reader::getId))
                .stream().map(this::toDto).toList();
    }

    public ReaderDto get(Long id) {
        Reader reader = readerMapper.selectById(id);
        if (reader == null) {
            throw new NotFoundException("读者不存在");
        }
        return toDto(reader);
    }

    public ReaderDto create(ReaderRequest request) {
        String cardNo = request.cardNo().trim();
        if (readerMapper.selectCount(new LambdaQueryWrapper<Reader>().eq(Reader::getCardNo, cardNo)) > 0) {
            throw new BusinessException("借书证号已存在");
        }
        Reader reader = new Reader();
        reader.setCardNo(cardNo);
        reader.setName(request.name().trim());
        reader.setPhone(request.phone());
        reader.setEmail(request.email());
        reader.setStatus(request.status() == null || request.status());
        readerMapper.insert(reader);
        return get(reader.getId());
    }

    public ReaderDto update(Long id, ReaderRequest request) {
        Reader reader = readerMapper.selectById(id);
        if (reader == null) {
            throw new NotFoundException("读者不存在");
        }
        String cardNo = request.cardNo().trim();
        if (readerMapper.selectCount(new LambdaQueryWrapper<Reader>()
                .eq(Reader::getCardNo, cardNo)
                .ne(Reader::getId, id)) > 0) {
            throw new BusinessException("借书证号已存在");
        }
        reader.setCardNo(cardNo);
        reader.setName(request.name().trim());
        reader.setPhone(request.phone());
        reader.setEmail(request.email());
        if (request.status() != null) {
            reader.setStatus(request.status());
        }
        readerMapper.updateById(reader);
        return get(id);
    }

    @Transactional
    public void delete(Long id) {
        Reader reader = readerMapper.selectById(id);
        if (reader == null) {
            throw new NotFoundException("读者不存在");
        }
        long activeBorrows = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getReaderId, id)
                .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED));
        if (activeBorrows > 0) {
            throw new BusinessException("该读者有未归还的图书，无法删除");
        }
        long totalRecords = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getReaderId, id));
        if (totalRecords > 0) {
            throw new BusinessException("该读者存在历史借阅记录，无法删除");
        }
        readerMapper.deleteById(id);
    }

    private ReaderDto toDto(Reader reader) {
        long activeCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getReaderId, reader.getId())
                .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED));
        return new ReaderDto(reader.getId(), reader.getCardNo(), reader.getName(), reader.getPhone(),
                reader.getEmail(), Boolean.TRUE.equals(reader.getStatus()), activeCount, reader.getCreatedAt());
    }
}
