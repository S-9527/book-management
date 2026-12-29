package com.example.library.infrastructure.persistence.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.application.dto.view.CategoryView;
import com.example.library.application.port.query.CategoryQueryPort;
import com.example.library.domain.model.Category;
import com.example.library.infrastructure.persistence.entity.BookPO;
import com.example.library.infrastructure.persistence.entity.CategoryPO;
import com.example.library.infrastructure.persistence.mapper.BookMapper;
import com.example.library.infrastructure.persistence.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryQueryAdapter implements CategoryQueryPort {

    private final CategoryMapper categoryMapper;
    private final BookMapper bookMapper;

    @Override
    public List<CategoryView> findAllWithBookCount() {
        return categoryMapper.selectList(new LambdaQueryWrapper<CategoryPO>()
                        .orderByAsc(CategoryPO::getId))
                .stream().map(po -> toView(po, countBooks(po.getId())))
                .toList();
    }

    @Override
    public CategoryView findWithBookCount(Long id) {
        CategoryPO po = categoryMapper.selectById(id);
        return po == null ? null : toView(po, countBooks(id));
    }

    @Override
    public long countBooks(Long categoryId) {
        return bookMapper.selectCount(new LambdaQueryWrapper<BookPO>()
                .eq(BookPO::getCategoryId, categoryId));
    }

    private CategoryView toView(CategoryPO po, long bookCount) {
        return CategoryView.of(Category.reconstitute(po.getId(), po.getName(), po.getDescription(), po.getCreatedAt()), bookCount);
    }
}
