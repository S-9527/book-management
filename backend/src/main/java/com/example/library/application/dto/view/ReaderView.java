package com.example.library.application.dto.view;

import lombok.Data;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReaderView {

    private Long id;
    private String cardNo;
    private String name;
    private String phone;
    private String email;
    private boolean status;
    private long activeBorrowCount;
    private Instant createdAt;

    public static ReaderView of(com.example.library.domain.model.Reader r, long activeBorrowCount) {
        return new ReaderView(r.getId(), r.getCardNo(), r.getName(), r.getPhone(),
                r.getEmail(), r.isActive(), activeBorrowCount, r.getCreatedAt());
    }
}
