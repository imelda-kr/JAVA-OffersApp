package com.example.OffersAPP.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class OfferItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOfferItem;

    private int quantity;

    private BigDecimal pricePerUnit;

    private BigDecimal totalPrice;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "offer_id")
    private Offer offer;

    public OfferItem() {
    }

    public OfferItem(Product product, Offer offer, int quantity, BigDecimal pricePerUnit) {
        this.product = product;
        this.offer = offer;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.totalPrice = pricePerUnit.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getIdOfferItem() {
        return idOfferItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public Product getProduct() {
        return product;
    }

    public Offer getOffer() {
        return offer;
    }

    public void updateQuantity(int quantity) {
        this.quantity = quantity;
        this.totalPrice = pricePerUnit.multiply(BigDecimal.valueOf(quantity));
    }

}
