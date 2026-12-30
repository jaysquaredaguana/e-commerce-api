package org.yearup.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CategoriesControllerTest
{
    private MockMvc mockMvc;
    private CategoryService categoryService;
    private ProductService productService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp()
    {
        categoryService = Mockito.mock(CategoryService.class);
        productService = Mockito.mock(ProductService.class);
        CategoriesController controller = new CategoriesController(categoryService, productService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void getAllCategories_shouldReturn200() throws Exception
    {
        List<Category> categories = Arrays.asList(new Category(1, "Electronics", "Gadgets"));
        when(categoryService.getAllCategories()).thenReturn(categories);

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoryId").value(1))
                .andExpect(jsonPath("$[0].name").value("Electronics"));
    }

    @Test
    void getById_shouldReturn200_whenExists() throws Exception
    {
        Category category = new Category(1, "Electronics", "Gadgets");
        when(categoryService.getById(1)).thenReturn(category);

        mockMvc.perform(get("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.name").value("Electronics"));
    }

    @Test
    void getById_shouldReturn404_whenNotFound() throws Exception
    {
        when(categoryService.getById(99)).thenReturn(null);

        mockMvc.perform(get("/categories/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProductsById_shouldReturn200_whenCategoryExists() throws Exception
    {
        Category category = new Category(1, "Electronics", "Gadgets");
        List<Product> products = Arrays.asList(new Product());
        when(categoryService.getById(1)).thenReturn(category);
        when(productService.listByCategoryId(1)).thenReturn(products);

        mockMvc.perform(get("/categories/1/products"))
                .andExpect(status().isOk());
    }

    @Test
    void getProductsById_shouldReturn404_whenCategoryNotFound() throws Exception
    {
        when(categoryService.getById(99)).thenReturn(null);

        mockMvc.perform(get("/categories/99/products"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addCategory_shouldReturn201() throws Exception
    {
        Category input = new Category(0, "Books", "Reading");
        Category saved = new Category(3, "Books", "Reading");
        when(categoryService.create(any(Category.class))).thenReturn(saved);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId").value(3))
                .andExpect(jsonPath("$.name").value("Books"));
    }

    @Test
    void updateCategory_shouldReturn200_whenExists() throws Exception
    {
        Category existing = new Category(1, "Old", "Old");
        Category updated = new Category(1, "New", "New");
        when(categoryService.getById(1)).thenReturn(existing);
        when(categoryService.update(eq(1), any(Category.class))).thenReturn(updated);

        mockMvc.perform(put("/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New"));
    }

    @Test
    void updateCategory_shouldReturn404_whenNotFound() throws Exception
    {
        Category updateInfo = new Category(99, "New", "New");
        when(categoryService.getById(99)).thenReturn(null);

        mockMvc.perform(put("/categories/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateInfo)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCategory_shouldReturn204_whenExists() throws Exception
    {
        Category existing = new Category(1, "Electronics", "Gadgets");
        when(categoryService.getById(1)).thenReturn(existing);

        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteCategory_shouldReturn404_whenNotFound() throws Exception
    {
        when(categoryService.getById(99)).thenReturn(null);

        mockMvc.perform(delete("/categories/99"))
                .andExpect(status().isNotFound());
    }
}
