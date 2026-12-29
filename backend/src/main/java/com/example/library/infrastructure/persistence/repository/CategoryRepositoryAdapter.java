package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.domain.model.Category;
import com.example.library.domain.repository.CategoryRepository;
import com.example.library.infrastructure.persistence.entity.CategoryPO;
import com.example.library.infrastructure.persistence.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final CategoryMapper categoryMapper;

    @Override
    public Optional<Category> findById(Long id) {
        return Optional.ofNullable(categoryMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public Category save(Category category) {
        CategoryPO po = toPO(category);
        if (category.getId() == null) {
            categoryMapper.insert(po);
            LambdaQueryWrapper<CategoryPO> q =
                    new LambdaQueryWrapper<CategoryPO>()
                            .eq(CategoryPO::getName, po.getName());
            return toDomain(categoryMapper.selectOne(q));
        }
        categoryMapper.updateById(po);
        return toDomain(categoryMapper.selectById(category.getId()));
    }

    @Override
    public void deleteById(Long id) {
        categoryMapper.deleteById(id);
    }

    private Category toDomain(CategoryPO po) {
        return Category.reconstitute(po.getId(), po.getName(), po.getDescription(), po.getCreatedAt());
    }

    private CategoryPO toPO(Category category) {
        CategoryPO po = new CategoryPO();
        po.setId(category.getId());
        po.setName(category.getName());
        po.setDescription(category.getDescription());
        po.setCreatedAt(category.getCreatedAt());
        return po;
    }
}
