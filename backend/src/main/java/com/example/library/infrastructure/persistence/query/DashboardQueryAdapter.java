package com.example.library.infrastructure.persistence.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.application.dto.view.DashboardStatsView;
import com.example.library.application.port.query.BookQueryPort;
import com.example.library.application.port.query.BorrowRecordQueryPort;
import com.example.library.application.port.query.DashboardQueryPort;
import com.example.library.application.port.query.ReaderQueryPort;
import com.example.library.infrastructure.persistence.entity.BookPO;
import com.example.library.infrastructure.persistence.mapper.BookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardQueryAdapter implements DashboardQueryPort {

    private final BookMapper bookMapper;
    private final ReaderQueryPort readerQueryPort;
    private final BorrowRecordQueryPort borrowRecordQueryPort;
    private final BookQueryPort bookQueryPort;

    @Override
    public DashboardStatsView stats() {
        var books = bookMapper.selectList(new LambdaQueryWrapper<BookPO>()
                .select(BookPO::getId, BookPO::getTotalCopies, BookPO::getAvailableCopies));
        long totalTitles = books.size();
        long totalCopies = books.stream().mapToLong(b -> b.getTotalCopies() == null ? 0 : b.getTotalCopies()).sum();
        long availableCopies = books.stream().mapToLong(b -> b.getAvailableCopies() == null ? 0 : b.getAvailableCopies()).sum();
        return new DashboardStatsView(
                totalTitles,
                totalCopies,
                availableCopies,
                readerQueryPort.countAll(),
                borrowRecordQueryPort.countActiveBorrows(),
                borrowRecordQueryPort.countOverdueBorrows(),
                bookQueryPort.categoryDistribution(),
                borrowRecordQueryPort.findTopBorrowedBooks(8),
                borrowRecordQueryPort.findRecent(8));
    }
}
