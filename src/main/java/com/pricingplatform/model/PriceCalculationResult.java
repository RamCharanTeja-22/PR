package com.pricingplatform.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PriceCalculationResult {
    private BigDecimal basePrice;
    private BigDecimal finalPrice;
    private List<String> breakdown;
    private Product product;
    private Customer customer;
    private int quantity;

    public PriceCalculationResult() {
        this.breakdown = new ArrayList<>();
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(BigDecimal finalPrice) {
        this.finalPrice = finalPrice;
    }

    public List<String> getBreakdown() {
        return breakdown;
    }

    public void setBreakdown(List<String> breakdown) {
        this.breakdown = breakdown;
    }

    public void addBreakdownStep(String step) {
        this.breakdown.add(step);
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
