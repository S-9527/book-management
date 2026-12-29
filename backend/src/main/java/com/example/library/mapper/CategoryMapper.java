package com.example.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.library.dto.NameValue;
import com.example.library.entity.Category;

import java.util.List;

public interface CategoryMapper extends BaseMapper<Category> {

    List<NameValue> countBooksByCategory();
}
