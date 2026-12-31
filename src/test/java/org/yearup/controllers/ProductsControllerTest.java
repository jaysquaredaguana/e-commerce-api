package org.yearup.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.yearup.models.Product;
import org.yearup.service.ProductService;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductsControllerTest
{
    private MockMvc mockMvc;
    private ProductService productService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp()
    {
        productService = Mockito.mock(ProductService.class);
        ProductsController controller = new ProductsController(productService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void getById_shouldReturn200_whenExists() throws Exception
    {
        Product product = new Product(1, "Phone", new BigDecimal("499.99"), 1, "Smartphone", "Black", 50, false, "phone.jpg");
        when(productService.getById(1)).thenReturn(product);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.name").value("Phone"))
                .andExpect(jsonPath("$.stock").value(50));
    }

    @Test
    void getById_shouldReturn404_whenNotFound() throws Exception
    {
        when(productService.getById(99)).thenReturn(null);

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateProduct_shouldReturn200_whenExists() throws Exception
    {
        Product existing = new Product(1, "Phone", new BigDecimal("499.99"), 1, "Smartphone", "Black", 50, false, "phone.jpg");
        Product updated = new Product(1, "Phone Pro", new BigDecimal("699.99"), 1, "Pro Smartphone", "Black", 75, true, "pro.jpg");

        when(productService.getById(1)).thenReturn(existing);
        when(productService.update(eq(1), any(Product.class))).thenReturn(updated);

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Phone Pro"))
                .andExpect(jsonPath("$.stock").value(75));
    }

    @Test
    void updateProduct_shouldReturn404_whenNotFound() throws Exception
    {
        Product updateInfo = new Product(99, "Phone", new BigDecimal("499.99"), 1, "Smartphone", "Black", 50, false, "phone.jpg");
        when(productService.getById(99)).thenReturn(null);

        mockMvc.perform(put("/products/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateInfo)))
                .andExpect(status().isNotFound());
    }
}
