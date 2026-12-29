package com.example.library.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.infrastructure.persistence.entity.ReaderPO;
import org.apache.ibatis.annotations.Param;

public interface ReaderMapper extends BaseMapper<ReaderPO> {

    IPage<ReaderPO> selectReaderPage(Page<ReaderPO> page, @Param("keyword") String keyword);
}
