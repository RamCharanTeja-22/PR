package com.pricingplatform.engine;

import com.pricingplatform.model.Customer;
import com.pricingplatform.model.Product;
import com.pricingplatform.model.PricingRule;
import groovy.lang.Binding;
import groovy.lang.GroovyShell;
import org.codehaus.groovy.control.CompilerConfiguration;
import org.codehaus.groovy.control.customizers.ImportCustomizer;
import org.codehaus.groovy.control.customizers.SecureASTCustomizer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GroovyRuleEngine {

    private final CompilerConfiguration config;

    public GroovyRuleEngine() {
        config = new CompilerConfiguration();
        
        SecureASTCustomizer secureCustomizer = new SecureASTCustomizer();
        
        secureCustomizer.setClosuresAllowed(true);
        secureCustomizer.setMethodDefinitionAllowed(false);
        secureCustomizer.setPackageAllowed(false);
        
        List<String> safeImports = Arrays.asList(
            "java.lang.Object",
            "java.lang.String", 
            "java.lang.Number",
            "java.lang.Integer",
            "java.lang.Double",
            "java.lang.Boolean",
            "java.math.BigDecimal",
            "java.util.List",
            "java.util.ArrayList"
        );
        secureCustomizer.setImportsWhitelist(safeImports);
        secureCustomizer.setStarImportsWhitelist(Arrays.asList());
        secureCustomizer.setStaticImportsWhitelist(Arrays.asList());
        secureCustomizer.setStaticStarImportsWhitelist(Arrays.asList());
        
        secureCustomizer.setIndirectImportCheckEnabled(true);
        
        config.addCompilationCustomizers(secureCustomizer);
        
        ImportCustomizer importCustomizer = new ImportCustomizer();
        config.addCompilationCustomizers(importCustomizer);
    }

    public BigDecimal executeRule(PricingRule rule, Product product, Customer customer, 
                                  int quantity, BigDecimal currentPrice, List<String> breakdown) {
        try {
            Binding binding = new Binding();
            binding.setVariable("product", product);
            binding.setVariable("customer", customer);
            binding.setVariable("qty", quantity);
            binding.setVariable("price", currentPrice.doubleValue());
            binding.setVariable("breakdown", breakdown);

            GroovyShell sandboxedShell = new GroovyShell(binding, config);
            
            sandboxedShell.evaluate(rule.getGroovyCode());

            Object priceResult = binding.getVariable("price");
            double newPrice = 0.0;
            
            if (priceResult instanceof Double) {
                newPrice = (Double) priceResult;
            } else if (priceResult instanceof BigDecimal) {
                newPrice = ((BigDecimal) priceResult).doubleValue();
            } else if (priceResult instanceof Integer) {
                newPrice = ((Integer) priceResult).doubleValue();
            } else {
                newPrice = Double.parseDouble(priceResult.toString());
            }

            return BigDecimal.valueOf(newPrice).setScale(2, BigDecimal.ROUND_HALF_UP);
        } catch (Exception e) {
            System.err.println("Error executing rule '" + rule.getName() + "': " + e.getMessage());
            e.printStackTrace();
            return currentPrice;
        }
    }

    public String evaluateRuleSafely(String groovyCode) {
        try {
            Binding binding = new Binding();
            binding.setVariable("product", new Product(1, "TEST-SKU", "Test Product", BigDecimal.valueOf(100)));
            binding.setVariable("customer", new Customer(1, "Test Customer", "TEST"));
            binding.setVariable("qty", 10);
            binding.setVariable("price", 100.0);
            binding.setVariable("breakdown", new ArrayList<String>());

            GroovyShell sandboxedShell = new GroovyShell(binding, config);
            sandboxedShell.evaluate(groovyCode);
            
            return "Rule validated successfully";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
