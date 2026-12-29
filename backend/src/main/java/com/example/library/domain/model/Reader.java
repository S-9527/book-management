package com.example.library.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reader {

    private Long id;
    private String cardNo;
    private String name;
    private String phone;
    private String email;
    private Boolean status;
    private Instant createdAt;

    public boolean isActive() {
        return Boolean.TRUE.equals(status);
    }
}
