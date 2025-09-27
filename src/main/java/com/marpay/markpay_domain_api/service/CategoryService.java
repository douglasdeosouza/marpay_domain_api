package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.category.Category;
import com.marpay.markpay_domain_api.domain.category.CategoryForm;
import com.marpay.markpay_domain_api.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public Category save(CategoryForm form) {
        Category category = new Category(form);
        return categoryRepository.save(category);
    }

    public Page<Category> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + id));
    }

    @Transactional
    public Category update(Long id, CategoryForm form) {
        Category category = findById(id);
        category.setName(form.getName());
        category.setIcon(form.getIcon());
        category.setColor(form.getColor());
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }
}
