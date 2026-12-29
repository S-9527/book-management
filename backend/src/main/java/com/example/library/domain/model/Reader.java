package com.example.library.domain.model;

import com.example.library.domain.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Setter(lombok.AccessLevel.PRIVATE)
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class Reader {

    private Long id;
    private String cardNo;
    private String name;
    private String phone;
    private String email;
    private Boolean status;
    private Instant createdAt;

    public static Reader create(String cardNo, String name, String phone,
                                String email, Boolean status) {
        Reader reader = new Reader();
        reader.updateDetails(cardNo, name, phone, email, status);
        return reader;
    }

    public void updateDetails(String cardNo, String name, String phone, String email, Boolean status) {
        String normalizedCardNo = requireText(cardNo, "借书证号");
        String normalizedName = requireText(name, "读者姓名");
        this.cardNo = normalizedCardNo;
        this.name = normalizedName;
        this.phone = phone;
        this.email = email;
        if (status != null) {
            this.status = status;
        }
    }

    public void ensureCanBorrow(long activeBorrowCount, int maxBorrows) {
        if (!isActive()) {
            throw new DomainException("该读者已被禁用，无法借阅");
        }
        if (activeBorrowCount >= maxBorrows) {
            throw new DomainException("该读者已达到最大借阅数量（" + maxBorrows + " 本）");
        }
    }

    public void ensureCanDelete(long activeBorrowCount, long totalBorrowCount) {
        if (activeBorrowCount > 0) {
            throw new DomainException("该读者有未归还的图书，无法删除");
        }
        if (totalBorrowCount > 0) {
            throw new DomainException("该读者存在历史借阅记录，无法删除");
        }
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(status);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new DomainException(fieldName + " 不能为空");
        }
        return value.trim();
    }

    public static Reader reconstitute(Long id, String cardNo, String name, String phone, String email, Boolean status, java.time.Instant createdAt) {
        Reader o = new Reader();
        o.id = id;
        o.cardNo = cardNo;
        o.name = name;
        o.phone = phone;
        o.email = email;
        o.status = status;
        o.createdAt = createdAt;
        return o;
    }
}
