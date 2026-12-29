package com.example.library.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverview {

    private long totalTitles;
    private long totalCopies;
    private long availableCopies;
    private long totalReaders;
    private long activeBorrows;
    private long overdueBorrows;
    private List<NameValue> categoryDistribution;
    private List<TopBook> topBooks;
    private List<BorrowRecord> recentRecords;
}
