package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.domain.model.Category;
import com.example.library.domain.repository.CategoryRepository;
import com.example.library.infrastructure.persistence.entity.CategoryPO;
import com.example.library.infrastructure.persistence.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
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
    public List<Category> findAllOrderById() {
        return categoryMapper.selectList(new LambdaQueryWrapper<CategoryPO>()
                        .orderByAsc(CategoryPO::getId))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByName(String name) {
        return categoryMapper.selectCount(new LambdaQueryWrapper<CategoryPO>()
                .eq(CategoryPO::getName, name)) > 0;
    }

    @Override
    public boolean existsByNameExcludingId(String name, Long id) {
        return categoryMapper.selectCount(new LambdaQueryWrapper<CategoryPO>()
                .eq(CategoryPO::getName, name)
                .ne(CategoryPO::getId, id)) > 0;
    }

    @Override
    public Category save(Category category) {
        CategoryPO po = toPO(category);
        categoryMapper.insert(po);
        return toDomain(categoryMapper.selectById(po.getId()));
    }

    @Override
    public Category update(Category category) {
        CategoryPO po = toPO(category);
        categoryMapper.updateById(po);
        return toDomain(categoryMapper.selectById(category.getId()));
    }

    @Override
    public void deleteById(Long id) {
        categoryMapper.deleteById(id);
    }

    @Override
    public List<CategoryCount> countBooksByCategory() {
        return categoryMapper.countBooksByCategory().stream()
                .map(nv -> new CategoryCount(nv.getName(), nv.getValue()))
                .toList();
    }

    private Category toDomain(CategoryPO po) {
        return new Category(po.getId(), po.getName(), po.getDescription(), po.getCreatedAt());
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
