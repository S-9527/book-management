package com.example.library.application.dto.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsView {

    private long totalTitles;
    private long totalCopies;
    private long availableCopies;
    private long totalReaders;
    private long activeBorrows;
    private long overdueBorrows;
    private List<NameValueView> categoryDistribution;
    private List<TopBookView> topBooks;
    private List<BorrowRecordView> recentRecords;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NameValueView {
        private String name;
        private long value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopBookView {
        private String title;
        private long count;
    }
}
