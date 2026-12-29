package com.example.library.domain.model;

import com.example.library.domain.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    private Long id;
    private String name;
    private String description;
    private Instant createdAt;

    public void rename(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new DomainException("分类名称 不能为空");
        }
        this.name = name.trim();
        this.description = description;
    }

    public void ensureCanDelete(long bookCount) {
        if (bookCount > 0) {
            throw new DomainException("该分类下还有 " + bookCount + " 本图书，无法删除");
        }
    }
}
