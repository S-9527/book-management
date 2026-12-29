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
        Reader reader = new Reader();
        reader.updateDetails(command.cardNo(), command.name(), command.phone(), command.email(),
                command.status() == null || command.status());
        if (readerRepository.existsByCardNo(reader.getCardNo())) {
            throw new DomainException("借书证号已存在");
        }
        return toView(readerRepository.save(reader));
    }

    public ReaderView update(Long id, ReaderCommand command) {
        Reader reader = readerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("读者不存在"));
        String candidateCardNo = command.cardNo() == null ? "" : command.cardNo().trim();
        if (candidateCardNo.isEmpty()) {
            throw new DomainException("借书证号不能为空");
        }
        if (readerRepository.existsByCardNoExcludingId(candidateCardNo, id)) {
            throw new DomainException("借书证号已存在");
        }
        reader.updateDetails(command.cardNo(), command.name(), command.phone(), command.email(), command.status());
        return toView(readerRepository.update(reader));
    }

    @Transactional
    public void delete(Long id) {
        Reader reader = readerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("读者不存在"));
        reader.ensureCanDelete(
                borrowRecordRepository.countByReaderIdAndStatus(id, BorrowStatus.BORROWED),
                borrowRecordRepository.countByReaderId(id));
        readerRepository.deleteById(id);
    }

    private ReaderView toView(Reader reader) {
        long activeCount = borrowRecordRepository.countByReaderIdAndStatus(reader.getId(), BorrowStatus.BORROWED);
        return new ReaderView(reader.getId(), reader.getCardNo(), reader.getName(), reader.getPhone(),
                reader.getEmail(), reader.isActive(), activeCount, reader.getCreatedAt());
    }
}
