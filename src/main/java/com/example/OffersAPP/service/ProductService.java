package com.example.OffersAPP.service;

import com.example.OffersAPP.model.Product;
import com.example.OffersAPP.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public void saveProduct(Product product) {

        validateProduct(product);

        if (product.getIdProduct() == 0 &&
                productRepository.existsByProductName(product.getProductName())) {
            throw new IllegalArgumentException("Product already exists");
        } //ako proivod ne postoji a vec imamo proizvod s tim imenom, dobivam gresku

        productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    private void validateProduct(Product product) {

        if (product.getProductName() == null ||
                product.getProductName().isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (product.getMeasureUnit() == null ||
                product.getMeasureUnit().isBlank()) {
            throw new IllegalArgumentException("Measure unit is required");
        }

        if (product.getPrice() == null ||
                product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        if (product.getCategory() == null) {
            throw new IllegalArgumentException("Category is required");
        }
    }
}