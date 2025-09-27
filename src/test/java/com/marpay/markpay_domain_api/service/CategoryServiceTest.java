package com.marpay.markpay_domain_api.service;

import com.marpay.markpay_domain_api.domain.category.Category;
import com.marpay.markpay_domain_api.domain.category.CategoryForm;
import com.marpay.markpay_domain_api.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;
    private CategoryForm categoryForm;

    @BeforeEach
    void setUp() {
        categoryForm = new CategoryForm();
        categoryForm.setName("Food");
        categoryForm.setIcon("restaurant");
        categoryForm.setColor("#FF0000");

        category = new Category(categoryForm);
        category.setCategoryId(1L);
    }

    @Test
    void save_shouldCreateAndReturnCategory() {
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        Category savedCategory = categoryService.save(categoryForm);

        assertThat(savedCategory).isNotNull();
        assertThat(savedCategory.getName()).isEqualTo("Food");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void findAll_shouldReturnPageOfCategories() {
        Page<Category> categoryPage = new PageImpl<>(List.of(category));
        when(categoryRepository.findAll(any(Pageable.class))).thenReturn(categoryPage);

        Page<Category> result = categoryService.findAll(Pageable.unpaged());

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(categoryRepository).findAll(any(Pageable.class));
    }

    @Test
    void findById_whenCategoryExists_shouldReturnCategory() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        Category foundCategory = categoryService.findById(1L);

        assertThat(foundCategory).isNotNull();
        assertThat(foundCategory.getCategoryId()).isEqualTo(1L);
    }

    @Test
    void findById_whenCategoryDoesNotExist_shouldThrowException() {
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.findById(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_shouldUpdateAndReturnCategory() {
        CategoryForm updateForm = new CategoryForm();
        updateForm.setName("Groceries");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        Category updatedCategory = categoryService.update(1L, updateForm);

        assertThat(updatedCategory).isNotNull();
        assertThat(updatedCategory.getName()).isEqualTo("Groceries");
        verify(categoryRepository).save(category);
    }

    @Test
    void deleteById_shouldCallRepositoryDelete() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        doNothing().when(categoryRepository).deleteById(1L);

        categoryService.deleteById(1L);

        verify(categoryRepository, times(1)).deleteById(1L);
    }
}
