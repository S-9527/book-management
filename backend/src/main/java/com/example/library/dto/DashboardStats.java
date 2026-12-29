package com.example.library.dto;

import java.util.List;

public record DashboardStats(
        long totalTitles,
        long totalCopies,
        long availableCopies,
        long totalReaders,
        long activeBorrows,
        long overdueBorrows,
        List<NameValue> categoryDistribution,
        List<TopBook> topBooks,
        List<BorrowRecordDto> recentRecords
) {
}
