package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest
{
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product phone;
    private Product laptop;
    private Product headphones;

    @BeforeEach
    void setUp()
    {
        phone = makeProduct("Phone", "500.00", "Black", false);
        laptop = makeProduct("Laptop", "900.00", "Gray", false);
        headphones = makeProduct("Headphones", "100.00", "Black", true);
    }

    @Test
    void search_withNoFilters_returnsAllProducts()
    {
        // arrange
        when(productRepository.findAll()).thenReturn(List.of(phone, laptop, headphones));

        // act
        List<Product> actual = productService.search(null, null, null, null);

        // assert
        assertEquals(List.of(phone, laptop, headphones), actual);
    }

    @Test
    void search_withPriceRange_includesProductsAtTheLimits()
    {
        // arrange
        when(productRepository.findAll()).thenReturn(List.of(phone, laptop, headphones));

        // act
        List<Product> actual = productService.search(null, new BigDecimal("100.00"), new BigDecimal("500.00"), null);

        // assert
        assertEquals(List.of(phone, headphones), actual);
    }

    @Test
    void search_withCategoryAndSubCategory_returnsOnlyMatches()
    {
        // arrange
        when(productRepository.findByCategoryId(1)).thenReturn(List.of(phone, laptop, headphones));

        // act
        List<Product> actual = productService.search(1, null, null, "Black");

        // assert
        assertEquals(List.of(phone, headphones), actual);
    }

    @Test
    void update_savesNewStock()
    {
        // arrange
        phone.setStock(50);
        when(productRepository.findById(1)).thenReturn(Optional.of(phone));

        Product changes = makeProduct("Phone", "500.00", "Black", false);
        changes.setStock(75);

        // act
        productService.update(1, changes);

        // assert
        assertEquals(75, phone.getStock());
    }

    private Product makeProduct(String name, String price, String subCategory, boolean featured)
    {
        Product product = new Product();
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setCategoryId(1);
        product.setSubCategory(subCategory);
        product.setFeatured(featured);
        return product;
    }


}
