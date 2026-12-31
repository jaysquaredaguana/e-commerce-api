package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductServiceTest
{
    private ProductRepository productRepository;
    private ProductService productService;

    @BeforeEach
    void setUp()
    {
        productRepository = mock(ProductRepository.class);
        productService = new ProductService(productRepository);
    }

    @Test
    void search_shouldReturnAllProducts_whenNoFiltersProvided_includingNonFeatured()
    {
        List<Product> mockProducts = Arrays.asList(
                new Product(1, "Phone", new BigDecimal("499.99"), 1, "Smartphone", "Black", 50, false, "phone.jpg"),
                new Product(2, "Laptop", new BigDecimal("899.99"), 1, "Laptop computer", "Gray", 30, true, "laptop.jpg")
        );
        when(productRepository.findAll()).thenReturn(mockProducts);

        List<Product> results = productService.search(null, null, null, null);

        assertEquals(2, results.size());
        assertEquals(false, results.get(0).isFeatured());
        assertEquals(true, results.get(1).isFeatured());
    }

    @Test
    void search_shouldFilterByCategoryId()
    {
        List<Product> cat1Products = Arrays.asList(
                new Product(1, "Phone", new BigDecimal("499.99"), 1, "Smartphone", "Black", 50, false, "phone.jpg")
        );
        when(productRepository.findByCategoryId(1)).thenReturn(cat1Products);

        List<Product> results = productService.search(1, null, null, null);

        assertEquals(1, results.size());
        assertEquals(1, results.get(0).getCategoryId());
    }

    @Test
    void search_shouldFilterByMinAndMaxPrice()
    {
        List<Product> mockProducts = Arrays.asList(
                new Product(1, "Cheap Item", new BigDecimal("10.00"), 1, "Desc", "Sub", 10, false, "img1.jpg"),
                new Product(2, "Mid Item", new BigDecimal("50.00"), 1, "Desc", "Sub", 10, false, "img2.jpg"),
                new Product(3, "Expensive Item", new BigDecimal("200.00"), 1, "Desc", "Sub", 10, false, "img3.jpg")
        );
        when(productRepository.findAll()).thenReturn(mockProducts);

        List<Product> results = productService.search(null, new BigDecimal("20.00"), new BigDecimal("100.00"), null);

        assertEquals(1, results.size());
        assertEquals("Mid Item", results.get(0).getName());
    }

    @Test
    void search_shouldFilterBySubCategory()
    {
        List<Product> mockProducts = Arrays.asList(
                new Product(1, "Item A", new BigDecimal("50.00"), 1, "Desc", "Black", 10, false, "img1.jpg"),
                new Product(2, "Item B", new BigDecimal("50.00"), 1, "Desc", "White", 10, false, "img2.jpg")
        );
        when(productRepository.findAll()).thenReturn(mockProducts);

        List<Product> results = productService.search(null, null, null, "black");

        assertEquals(1, results.size());
        assertEquals("Item A", results.get(0).getName());
    }

    @Test
    void search_shouldReturnEmptyList_whenNoMatchesFound()
    {
        List<Product> mockProducts = Arrays.asList(
                new Product(1, "Item A", new BigDecimal("50.00"), 1, "Desc", "Black", 10, false, "img1.jpg")
        );
        when(productRepository.findAll()).thenReturn(mockProducts);

        List<Product> results = productService.search(null, new BigDecimal("500.00"), null, null);

        assertEquals(0, results.size());
    }

    @Test
    void update_shouldPersistAllEditableFieldsIncludingStock()
    {
        Product existing = new Product(1, "Old Name", new BigDecimal("10.00"), 1, "Old Desc", "Old Sub", 10, false, "old.jpg");
        Product updateInfo = new Product(1, "New Name", new BigDecimal("20.00"), 2, "New Desc", "New Sub", 25, true, "new.jpg");

        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.update(1, updateInfo);

        assertEquals("New Name", result.getName());
        assertEquals(new BigDecimal("20.00"), result.getPrice());
        assertEquals(2, result.getCategoryId());
        assertEquals("New Desc", result.getDescription());
        assertEquals("New Sub", result.getSubCategory());
        assertEquals(25, result.getStock());
        assertEquals(true, result.isFeatured());
        assertEquals("new.jpg", result.getImageUrl());
    }
}
