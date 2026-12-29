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
public class Category {

    private Long id;
    private String name;
    private String description;
    private Instant createdAt;

    public static Category create(String name, String description) {
        Category category = new Category();
        category.rename(name, description);
        return category;
    }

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

    public static Category reconstitute(Long id, String name, String description, java.time.Instant createdAt) {
        Category o = new Category();
        o.id = id;
        o.name = name;
        o.description = description;
        o.createdAt = createdAt;
        return o;
    }
}
