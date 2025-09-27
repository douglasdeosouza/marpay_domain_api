package com.marpay.markpay_domain_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marpay.markpay_domain_api.domain.category.Category;
import com.marpay.markpay_domain_api.domain.category.CategoryForm;
import com.marpay.markpay_domain_api.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryController categoryController;

    private Category category;
    private CategoryForm categoryForm;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(categoryController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
        this.objectMapper = new ObjectMapper();

        categoryForm = new CategoryForm();
        categoryForm.setName("Food");
        categoryForm.setIcon("restaurant");
        categoryForm.setColor("#FF0000");

        category = new Category(categoryForm);
        category.setCategoryId(1L);
    }

    @Test
    void create_shouldReturnCreatedCategory() throws Exception {
        when(categoryService.save(any(CategoryForm.class))).thenReturn(category);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryForm)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId").value(1L))
                .andExpect(jsonPath("$.name").value("Food"));
    }

    @Test
    void list_shouldReturnPageOfCategories() throws Exception {
        Page<Category> categoryPage = new PageImpl<>(List.of(category)); // Corrected line
        when(categoryService.findAll(any())).thenReturn(categoryPage);

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].categoryId").value(1L))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getById_shouldReturnCategory() throws Exception {
        when(categoryService.findById(1L)).thenReturn(category);

        mockMvc.perform(get("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(1L))
                .andExpect(jsonPath("$.name").value("Food"));
    }

    @Test
    void update_shouldReturnUpdatedCategory() throws Exception {
        when(categoryService.update(eq(1L), any(CategoryForm.class))).thenReturn(category);

        mockMvc.perform(put("/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryForm)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(1L));
    }

    @Test
    void delete_shouldReturnNoContent() throws Exception {
        doNothing().when(categoryService).deleteById(1L);

        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isNoContent());
    }
}
