package com.example.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReaderDto {

    private Long id;
    private String cardNo;
    private String name;
    private String phone;
    private String email;
    private boolean status;
    private long activeBorrowCount;
    private Instant createdAt;
}
