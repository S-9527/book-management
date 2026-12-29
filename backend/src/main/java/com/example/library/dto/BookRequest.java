package com.example.library.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookRequest(
        @NotBlank(message = "ISBN 不能为空")
        @Size(max = 20, message = "ISBN 不能超过 20 个字符")
        String isbn,
        @NotBlank(message = "书名不能为空")
        @Size(max = 200, message = "书名不能超过 200 个字符")
        String title,
        @NotBlank(message = "作者不能为空")
        @Size(max = 100, message = "作者不能超过 100 个字符")
        String author,
        @Size(max = 100, message = "出版社不能超过 100 个字符")
        String publisher,
        LocalDate publishDate,
        @NotNull(message = "请选择图书分类")
        Long categoryId,
        @NotNull(message = "价格不能为空")
        @DecimalMin(value = "0", message = "价格不能为负数")
        BigDecimal price,
        @NotNull(message = "馆藏数量不能为空")
        @Min(value = 0, message = "馆藏数量不能为负数")
        Integer totalCopies,
        String description,
        @Size(max = 20, message = "封面色值不能超过 20 个字符")
        String coverColor
) {
}
