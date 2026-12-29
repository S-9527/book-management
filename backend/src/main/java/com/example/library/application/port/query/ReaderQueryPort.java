package com.example.library.application.port.query;

import com.example.library.application.dto.query.ReaderQuery;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.dto.view.ReaderView;

import java.util.List;
import java.util.Optional;

/**
 * 读侧端口：读者分页检索与全量列表。
 */
public interface ReaderQueryPort {

    PageView<ReaderView> search(ReaderQuery query);

    List<ReaderView> findAllWithActiveBorrowCount();

    Optional<ReaderView> findById(Long id);

    long countActiveBorrows(Long readerId);

    long countBorrowRecords(Long readerId);

    long countAll();

}
