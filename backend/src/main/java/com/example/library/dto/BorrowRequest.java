package com.example.library.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BorrowRequest(
        @NotNull(message = "请选择图书") Long bookId,
        @NotNull(message = "请选择读者") Long readerId,
        @Min(value = 1, message = "借阅天数至少为 1 天")
        @Max(value = 180, message = "借阅天数不能超过 180 天")
        Integer borrowDays,
        @Size(max = 255, message = "备注不能超过 255 个字符")
        String remark
) {
    public int effectiveBorrowDays() {
        return borrowDays == null ? 30 : borrowDays;
    }
}
