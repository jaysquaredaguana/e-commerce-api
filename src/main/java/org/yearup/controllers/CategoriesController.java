package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

/**
 * REST controller exposing CRUD endpoints for product categories
 * and category-filtered product listings.
 */
@RestController
@RequestMapping("categories")
@CrossOrigin
public class CategoriesController
{
    private final CategoryService categoryService;
    private final ProductService productService;

    public CategoriesController(CategoryService categoryService, ProductService productService)
    {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    /**
     * Retrieves all categories. Publicly accessible.
     *
     * @return a list of all Category records
     */
    @GetMapping("")
    @PreAuthorize("permitAll()")
    public List<Category> getAll()
    {
        return categoryService.getAllCategories();
    }

    /**
     * Retrieves a single category by its ID. Publicly accessible.
     *
     * @param id the category primary key
     * @return the matching Category
     * @throws ResponseStatusException with 404 NOT_FOUND if the category does not exist
     */
    @GetMapping("{id}")
    @PreAuthorize("permitAll()")
    public Category getById(@PathVariable int id)
    {
        Category category = categoryService.getById(id);
        if (category == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return category;
    }

    /**
     * Retrieves all products belonging to a specific category. Publicly accessible.
     *
     * @param categoryId the parent category ID
     * @return a list of Product items in the given category
     * @throws ResponseStatusException with 404 NOT_FOUND if the category does not exist
     */
    @GetMapping("{categoryId}/products")
    @PreAuthorize("permitAll()")
    public List<Product> getProductsById(@PathVariable int categoryId)
    {
        // Verify the parent category exists before querying products
        Category category = categoryService.getById(categoryId);
        if (category == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return productService.listByCategoryId(categoryId);
    }

    /**
     * Creates a new category. Restricted to ROLE_ADMIN.
     *
     * @param category the category payload to create
     * @return 201 CREATED containing the saved Category
     */
    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Category> addCategory(@RequestBody Category category)
    {
        Category saved = categoryService.create(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Updates an existing category by ID. Restricted to ROLE_ADMIN.
     *
     * @param id       the ID of the category to update
     * @param category the updated category fields
     * @return the updated Category
     * @throws ResponseStatusException with 404 NOT_FOUND if the category does not exist
     */
    @PutMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Category updateCategory(@PathVariable int id, @RequestBody Category category)
    {
        // Return 404 before attempting an update on a missing ID
        if (categoryService.getById(id) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return categoryService.update(id, category);
    }

    /**
     * Deletes a category by ID. Restricted to ROLE_ADMIN.
     *
     * @param id the ID of the category to delete
     * @return 204 NO_CONTENT on successful deletion
     * @throws ResponseStatusException with 404 NOT_FOUND if the category does not exist
     */
    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id)
    {
        // Return 404 before attempting to delete a non-existent category
        if (categoryService.getById(id) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
