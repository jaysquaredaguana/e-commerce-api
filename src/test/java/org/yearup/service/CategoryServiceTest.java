package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest
{
    private CategoryRepository categoryRepository;
    private CategoryService categoryService;

    @BeforeEach
    void setUp()
    {
        categoryRepository = mock(CategoryRepository.class);
        categoryService = new CategoryService(categoryRepository);
    }

    @Test
    void getAllCategories_shouldReturnAllCategories()
    {
        List<Category> mockCategories = Arrays.asList(
                new Category(1, "Electronics", "Gadgets"),
                new Category(2, "Fashion", "Clothing")
        );
        when(categoryRepository.findAll()).thenReturn(mockCategories);

        List<Category> result = categoryService.getAllCategories();

        assertEquals(2, result.size());
        assertEquals("Electronics", result.get(0).getName());
    }

    @Test
    void getById_shouldReturnCategory_whenExists()
    {
        Category category = new Category(1, "Electronics", "Gadgets");
        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));

        Category result = categoryService.getById(1);

        assertNotNull(result);
        assertEquals("Electronics", result.getName());
    }

    @Test
    void getById_shouldReturnNull_whenNotFound()
    {
        when(categoryRepository.findById(99)).thenReturn(Optional.empty());

        Category result = categoryService.getById(99);

        assertNull(result);
    }

    @Test
    void create_shouldSaveAndReturnCategory()
    {
        Category category = new Category(0, "Books", "Reading materials");
        Category saved = new Category(3, "Books", "Reading materials");
        when(categoryRepository.save(any(Category.class))).thenReturn(saved);

        Category result = categoryService.create(category);

        assertNotNull(result);
        assertEquals(3, result.getCategoryId());
        assertEquals("Books", result.getName());
    }

    @Test
    void update_shouldUpdateAndReturnCategory()
    {
        Category existing = new Category(1, "Old Name", "Old Desc");
        Category updateInfo = new Category(1, "New Name", "New Desc");
        when(categoryRepository.findById(1)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(any(Category.class))).thenReturn(updateInfo);

        Category result = categoryService.update(1, updateInfo);

        assertNotNull(result);
        assertEquals("New Name", result.getName());
    }

    @Test
    void delete_shouldCallRepositoryDelete()
    {
        doNothing().when(categoryRepository).deleteById(1);

        categoryService.delete(1);

        verify(categoryRepository, times(1)).deleteById(1);
    }
}
