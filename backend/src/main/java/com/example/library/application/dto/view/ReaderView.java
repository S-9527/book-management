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
}
