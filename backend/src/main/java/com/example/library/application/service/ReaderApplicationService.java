package com.example.library.application.service;

import com.example.library.application.dto.command.ReaderCommand;
import com.example.library.application.dto.query.ReaderQuery;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.dto.view.ReaderView;
import com.example.library.application.port.query.ReaderQueryPort;
import com.example.library.domain.exception.DomainException;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.Reader;
import com.example.library.domain.repository.ReaderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReaderApplicationService {

    private final ReaderRepository readerRepository;
    private final ReaderQueryPort readerQueryPort;

    public PageView<ReaderView> page(ReaderQuery query) {
        return readerQueryPort.search(query);
    }

    public List<ReaderView> listAll() {
        return readerQueryPort.findAllWithActiveBorrowCount();
    }

    public ReaderView get(Long id) {
        return readerQueryPort.findById(id)
                .orElseThrow(() -> new NotFoundException("读者不存在"));
    }

    public ReaderView create(ReaderCommand command) {
        Reader reader = Reader.create(command.cardNo(), command.name(), command.phone(), command.email(),
                command.status() == null || command.status());
        if (readerRepository.findByCardNo(reader.getCardNo()).isPresent()) {
            throw new DomainException("借书证号已存在");
        }
        Reader saved = readerRepository.save(reader);
        return get(saved.getId());
    }

    public ReaderView update(Long id, ReaderCommand command) {
        Reader reader = readerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("读者不存在"));
        String candidateCardNo = command.cardNo() == null ? "" : command.cardNo().trim();
        if (candidateCardNo.isEmpty()) {
            throw new DomainException("借书证号 不能为空");
        }
        readerRepository.findByCardNo(candidateCardNo)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DomainException("借书证号已存在");
                });
        reader.updateDetails(command.cardNo(), command.name(), command.phone(), command.email(), command.status());
        readerRepository.save(reader);
        return get(id);
    }

    @Transactional
    public void delete(Long id) {
        Reader reader = readerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("读者不存在"));
        reader.ensureCanDelete(readerQueryPort.countActiveBorrows(id), readerQueryPort.countBorrowRecords(id));
        readerRepository.deleteById(id);
    }
}
