package com.example.library.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.infrastructure.persistence.entity.BookPO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BookMapper extends BaseMapper<BookPO> {

    IPage<BookPO> selectBookPage(Page<BookPO> page,
                                 @Param("keyword") String keyword,
                                 @Param("categoryId") Long categoryId,
                                 @Param("onlyAvailable") boolean onlyAvailable);

    BookPO selectBookDetail(@Param("id") Long id);

    @org.apache.ibatis.annotations.Select("""
            SELECT id, isbn, title, author, publisher, publish_date, category_id,
                   price, total_copies, available_copies, description, cover_color,
                   created_at, updated_at
            FROM books
            WHERE id = #{id}
            FOR UPDATE
            """)
    BookPO selectForUpdate(@Param("id") Long id);

    List<BookPO> selectAvailableBooks(@Param("limit") int limit);
}
