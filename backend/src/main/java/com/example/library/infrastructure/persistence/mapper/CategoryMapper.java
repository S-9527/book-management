package com.example.library.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.library.domain.model.NameValue;
import com.example.library.infrastructure.persistence.entity.CategoryPO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CategoryMapper extends BaseMapper<CategoryPO> {

    List<NameValue> countBooksByCategory();
}
