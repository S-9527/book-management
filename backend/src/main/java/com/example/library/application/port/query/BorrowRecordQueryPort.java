package com.example.library.application.port.query;

import com.example.library.application.dto.query.BorrowQuery;
import com.example.library.application.dto.view.BorrowRecordView;
import com.example.library.application.dto.view.DashboardStatsView;
import com.example.library.application.dto.view.PageView;

import java.util.List;
import java.util.Optional;

/**
 * 读侧端口：借阅记录检索、统计与逾期扫描。
 */
public interface BorrowRecordQueryPort {

    PageView<BorrowRecordView> search(BorrowQuery query);

    Optional<BorrowRecordView> findById(Long id);

    List<BorrowRecordView> findRecent(int limit);

    List<DashboardStatsView.TopBookView> findTopBorrowedBooks(int limit);

    List<BorrowRecordView> findOverdueUnnotified(int limit);

    long countActiveBorrows();

    long countOverdueBorrows();

    long countActiveBorrowsByReader(Long readerId);

}
