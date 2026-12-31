package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service layer responsible for managing products.
 * Handles product retrieval, searching, creation, updates, and deletion.
 * Delegates persistence operations to ProductRepository.
 */
@Service
public class ProductService
{
    private final ProductRepository productRepository;

    // Constructor injection ensures ProductRepository is immutable and required
    public ProductService(ProductRepository productRepository)
    {
        this.productRepository = productRepository;
    }

    /**
     * Searches for products using optional category, price, and subcategory filters.
     * Retrieves all products or limits the initial results to a specific category,
     * then applies the remaining filters in memory.
     */
    public List<Product> search(Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice, String subCategory)
    {
        // Retrieve products by category when provided; otherwise retrieve all products
        List<Product> products = categoryId != null
                ? productRepository.findByCategoryId(categoryId)
                : productRepository.findAll();

        // Apply optional filters; null parameters are ignored
        return products.stream()
                       .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                       .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                       .filter(p -> subCategory == null || subCategory.equalsIgnoreCase(p.getSubCategory()))
                       .toList();
    }

    /**
     * Retrieves all products belonging to a specific category.
     *
     * @param categoryId the primary key of the category
     * @return a list of products associated with the given category
     */
    public List<Product> listByCategoryId(int categoryId)
    {
        return productRepository.findByCategoryId(categoryId);
    }

    /**
     * Finds a single product by its unique ID.
     *
     * @param productId the primary key of the product
     * @return the matching Product, or null if not found
     */
    public Product getById(int productId)
    {
        return productRepository.findById(productId).orElse(null);
    }

    /**
     * Persists a new product record.
     *
     * @param product the product payload to insert
     * @return the saved Product with its generated database ID
     */
    public Product create(Product product)
    {
        // Reset ID to 0 so JPA performs an INSERT rather than overwriting an existing row
        product.setProductId(0);
        return productRepository.save(product);
    }

    /**
     * Updates an existing product's information.
     * Copies all editable fields (name, price, categoryId, description, subCategory, stock, featured, imageUrl)
     * onto the existing entity before saving.
     *
     * @param productId the ID of the product to update
     * @param product   the updated product fields
     * @return the persisted Product entity
     * @throws java.util.NoSuchElementException if no product exists with the given ID
     */
    public Product update(int productId, Product product)
    {
        // Fetch existing entity first so its identity is preserved
        Product existing = productRepository.findById(productId).orElseThrow();

        // Update all editable product fields including stock
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setCategoryId(product.getCategoryId());
        existing.setDescription(product.getDescription());
        existing.setSubCategory(product.getSubCategory());
        existing.setStock(product.getStock());
        existing.setFeatured(product.isFeatured());
        existing.setImageUrl(product.getImageUrl());

        return productRepository.save(existing);
    }

    /**
     * Deletes a product by its ID.
     *
     * @param productId the primary key of the product to remove
     */
    public void delete(int productId)
    {
        productRepository.deleteById(productId);
    }
}
