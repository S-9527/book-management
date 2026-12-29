package com.example.library.application.service;

import com.example.library.application.dto.view.DashboardStatsView;
import com.example.library.domain.model.Book;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.domain.model.DashboardOverview;
import com.example.library.domain.repository.BookRepository;
import com.example.library.domain.repository.BorrowRecordRepository;
import com.example.library.domain.repository.ReaderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardApplicationService {

    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final BorrowApplicationService borrowApplicationService;

    public DashboardStatsView stats() {
        List<Book> books = bookRepository.findAllForStats();
        long totalTitles = books.size();
        long totalCopies = books.stream().mapToLong(b -> b.getTotalCopies() == null ? 0 : b.getTotalCopies()).sum();
        long availableCopies = books.stream().mapToLong(b -> b.getAvailableCopies() == null ? 0 : b.getAvailableCopies()).sum();
        long totalReaders = readerRepository.countAll();
        long activeBorrows = borrowRecordRepository.countByStatus(BorrowStatus.BORROWED);
        Instant now = Instant.now();
        long overdueBorrows = borrowRecordRepository.countByStatusAndDueBefore(BorrowStatus.BORROWED, now);
        DashboardOverview overview = new DashboardOverview(
                totalTitles, totalCopies, availableCopies, totalReaders, activeBorrows, overdueBorrows,
                bookRepository.countBooksByCategory(),
                borrowRecordRepository.findTopBorrowedBooks(8),
                borrowRecordRepository.findRecent(8)
        );
        return new DashboardStatsView(
                overview.getTotalTitles(),
                overview.getTotalCopies(),
                overview.getAvailableCopies(),
                overview.getTotalReaders(),
                overview.getActiveBorrows(),
                overview.getOverdueBorrows(),
                overview.getCategoryDistribution().stream()
                        .map(nv -> new DashboardStatsView.NameValueView(nv.getName(), nv.getValue())).toList(),
                overview.getTopBooks().stream()
                        .map(tb -> new DashboardStatsView.TopBookView(tb.getTitle(), tb.getCount())).toList(),
                overview.getRecentRecords().stream()
                        .map(r -> borrowApplicationService.toView(r, now)).toList()
        );
    }
}
