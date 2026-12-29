package com.example.library.application.service;

import com.example.library.application.dto.command.ReaderCommand;
import com.example.library.application.dto.query.ReaderQuery;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.dto.view.ReaderView;
import com.example.library.domain.exception.DomainException;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.domain.model.PageResult;
import com.example.library.domain.model.Reader;
import com.example.library.domain.repository.BorrowRecordRepository;
import com.example.library.domain.repository.ReaderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReaderApplicationService {

    private final ReaderRepository readerRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    public PageView<ReaderView> page(ReaderQuery query) {
        int safePage = Math.max(query.page(), 1);
        int safeSize = Math.min(Math.max(query.size(), 1), 100);
        String keyword = query.keyword() == null ? null : query.keyword().trim();
        PageResult<Reader> result = readerRepository.search(keyword, safePage, safeSize);
        return new PageView<>(result.getContent().stream().map(this::toView).toList(),
                result.getTotalElements(), result.getTotalPages(), safePage, safeSize);
    }

    public List<ReaderView> listAll() {
        return readerRepository.findAllOrderById().stream().map(this::toView).toList();
    }

    public ReaderView get(Long id) {
        return toView(readerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("读者不存在")));
    }

    public ReaderView create(ReaderCommand command) {
        String cardNo = command.cardNo().trim();
        if (readerRepository.existsByCardNo(cardNo)) {
            throw new DomainException("借书证号已存在");
        }
        Reader reader = new Reader();
        reader.setCardNo(cardNo);
        reader.setName(command.name().trim());
        reader.setPhone(command.phone());
        reader.setEmail(command.email());
        reader.setStatus(command.status() == null || command.status());
        return toView(readerRepository.save(reader));
    }

    public ReaderView update(Long id, ReaderCommand command) {
        Reader reader = readerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("读者不存在"));
        String cardNo = command.cardNo().trim();
        if (readerRepository.existsByCardNoExcludingId(cardNo, id)) {
            throw new DomainException("借书证号已存在");
        }
        reader.setCardNo(cardNo);
        reader.setName(command.name().trim());
        reader.setPhone(command.phone());
        reader.setEmail(command.email());
        if (command.status() != null) {
            reader.setStatus(command.status());
        }
        return toView(readerRepository.update(reader));
    }

    @Transactional
    public void delete(Long id) {
        readerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("读者不存在"));
        if (borrowRecordRepository.countByReaderIdAndStatus(id, BorrowStatus.BORROWED) > 0) {
            throw new DomainException("该读者有未归还的图书，无法删除");
        }
        if (borrowRecordRepository.countByReaderId(id) > 0) {
            throw new DomainException("该读者存在历史借阅记录，无法删除");
        }
        readerRepository.deleteById(id);
    }

    private ReaderView toView(Reader reader) {
        long activeCount = borrowRecordRepository.countByReaderIdAndStatus(reader.getId(), BorrowStatus.BORROWED);
        return new ReaderView(reader.getId(), reader.getCardNo(), reader.getName(), reader.getPhone(),
                reader.getEmail(), reader.isActive(), activeCount, reader.getCreatedAt());
    }
}
