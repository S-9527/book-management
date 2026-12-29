package com.example.library.domain.repository;

import com.example.library.domain.model.Reader;

import java.util.Optional;

/**
 * 读者聚合仓储。
 */
public interface ReaderRepository {

    Optional<Reader> findById(Long id);

    Optional<Reader> findByCardNo(String cardNo);

    Reader save(Reader reader);

    void deleteById(Long id);
}
