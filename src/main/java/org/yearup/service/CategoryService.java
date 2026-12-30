package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

/**
 * Service layer responsible for managing product categories.
 * Delegates persistence operations.
 */
@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    // Constructor injection ensures CategoryRepository is immutable and required
    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Retrieves all available categories from the database.
     *
     * @return a list of all Category records
     */
    public List<Category> getAllCategories()
    {
        return categoryRepository.findAll();
    }

    /**
     * Finds a single category by its unique ID.
     *
     * @param categoryId the primary key of the category
     * @return the matching Category, or null if not found
     */
    public Category getById(int categoryId)
    {
        return categoryRepository.findById(categoryId).orElse(null);
    }

    /**
     * Persists a new category record.
     *
     * @param category the category payload to insert
     * @return the saved Category with its generated database ID
     */
    public Category create(Category category)
    {
        // Reset ID to 0 so JPA performs an INSERT rather than overwriting an existing row
        category.setCategoryId(0);
        return categoryRepository.save(category);
    }

    /**
     * Updates an existing category's name and description.
     *
     * @param categoryId the ID of the category to update
     * @param category   the updated category fields
     * @return the persisted Category entity
     * @throws java.util.NoSuchElementException if no category exists with the given ID
     */
    public Category update(int categoryId, Category category)
    {
        // Fetch existing entity first so unmanaged fields are preserved
        Category existing = categoryRepository.findById(categoryId).orElseThrow();
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        return categoryRepository.save(existing);
    }

    /**
     * Deletes a category by its ID.
     *
     * @param categoryId the primary key of the category to remove
     */
    public void delete(int categoryId)
    {
        categoryRepository.deleteById(categoryId);
    }
}
