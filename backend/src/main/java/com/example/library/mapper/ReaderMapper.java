package com.example.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.entity.Reader;
import org.apache.ibatis.annotations.Param;

public interface ReaderMapper extends BaseMapper<Reader> {

    IPage<Reader> selectReaderPage(Page<Reader> page, @Param("keyword") String keyword);
}
