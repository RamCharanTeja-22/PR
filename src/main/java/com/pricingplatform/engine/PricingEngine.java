package com.pricingplatform.engine;

import com.pricingplatform.dao.CustomerDAO;
import com.pricingplatform.dao.PricingRuleDAO;
import com.pricingplatform.dao.ProductDAO;
import com.pricingplatform.model.Customer;
import com.pricingplatform.model.PriceCalculationResult;
import com.pricingplatform.model.PricingRule;
import com.pricingplatform.model.Product;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PricingEngine {
    private final ProductDAO productDAO;
    private final CustomerDAO customerDAO;
    private final PricingRuleDAO ruleDAO;
    private final GroovyRuleEngine groovyEngine;

    public PricingEngine() {
        this.productDAO = new ProductDAO();
        this.customerDAO = new CustomerDAO();
        this.ruleDAO = new PricingRuleDAO();
        this.groovyEngine = new GroovyRuleEngine();
    }

    public PriceCalculationResult calculatePrice(int productId, int customerId, int quantity) throws SQLException {
        Product product = productDAO.getById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + productId);
        }

        Customer customer = customerDAO.getById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found: " + customerId);
        }

        PriceCalculationResult result = new PriceCalculationResult();
        result.setProduct(product);
        result.setCustomer(customer);
        result.setQuantity(quantity);

        BigDecimal currentPrice = product.getBasePrice();
        result.setBasePrice(currentPrice);
        result.addBreakdownStep(String.format("Base price: $%.2f", currentPrice));

        List<PricingRule> activeRules = ruleDAO.getActiveRules();
        List<String> breakdown = new ArrayList<>();
        breakdown.add(String.format("Base price: $%.2f", currentPrice));

        for (PricingRule rule : activeRules) {
            BigDecimal previousPrice = currentPrice;
            currentPrice = groovyEngine.executeRule(rule, product, customer, quantity, currentPrice, breakdown);
            
            if (!currentPrice.equals(previousPrice)) {
                result.addBreakdownStep(String.format("After '%s': $%.2f", rule.getName(), currentPrice));
                System.out.println(String.format("Rule '%s' applied: $%.2f -> $%.2f", 
                    rule.getName(), previousPrice, currentPrice));
            }
        }

        result.getBreakdown().addAll(breakdown.subList(1, breakdown.size()));
        result.setFinalPrice(currentPrice);

        return result;
    }
}
