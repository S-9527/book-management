package com.example.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.entity.Book;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BookMapper extends BaseMapper<Book> {

    IPage<Book> selectBookPage(Page<Book> page,
                               @Param("keyword") String keyword,
                               @Param("categoryId") Long categoryId,
                               @Param("onlyAvailable") boolean onlyAvailable);

    Book selectBookDetail(@Param("id") Long id);

    List<Book> selectAvailableBooks(@Param("limit") int limit);
}
