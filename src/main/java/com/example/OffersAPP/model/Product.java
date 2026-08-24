package com.example.OffersAPP.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProduct;

    private String productName;
    private String measureUnit;
    private BigDecimal price;

    // Promjena: Tip polja je sada ProductCategory Enum
    @Enumerated(EnumType.STRING)
    private ProductCategory category;

    public Product() {}

    // Ažuriran konstruktor
    public Product(String productName, String measureUnit, BigDecimal price, ProductCategory category) {
        this.productName = productName;
        this.measureUnit = measureUnit;
        this.price = price;
        this.category = category;
    }

    // Getteri i Setteri
    public long getIdProduct() {
        return idProduct;
    }

    public void setIdProduct(long idProduct) {
        this.idProduct = idProduct;
    }


    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getMeasureUnit() {
        return measureUnit;
    }

    public void setMeasureUnit(String measureUnit) {
        this.measureUnit = measureUnit;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public void setCategory(ProductCategory category) {
        this.category = category;
    }


}