package com.example.library.application.port.query;

import com.example.library.application.dto.query.BookQuery;
import com.example.library.application.dto.view.BookView;
import com.example.library.application.dto.view.NameValueView;
import com.example.library.application.dto.view.PageView;

import java.util.List;
import java.util.Optional;

/**
 * 读侧端口：图书分页检索、可借列表、统计分布。
 */
public interface BookQueryPort {

    PageView<BookView> search(BookQuery query);

    List<BookView> findAvailable(int limit);

    List<NameValueView> categoryDistribution();

    Optional<BookView> findById(Long id);

    long countActiveBorrows(Long bookId);

    long countBorrowRecords(Long bookId);

}
