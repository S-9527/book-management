package com.example.library.domain.repository;

import com.example.library.domain.model.PageResult;
import com.example.library.domain.model.Reader;

import java.util.List;
import java.util.Optional;

public interface ReaderRepository {

    PageResult<Reader> search(String keyword, int page, int size);

    List<Reader> findAllOrderById();

    Optional<Reader> findById(Long id);

    boolean existsByCardNo(String cardNo);

    boolean existsByCardNoExcludingId(String cardNo, Long id);

    Reader save(Reader reader);

    Reader update(Reader reader);

    void deleteById(Long id);

    long countAll();
}
