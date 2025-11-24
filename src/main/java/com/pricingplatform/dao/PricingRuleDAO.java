package com.pricingplatform.dao;

import com.pricingplatform.db.DatabaseConnection;
import com.pricingplatform.model.PricingRule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PricingRuleDAO {

    public List<PricingRule> getActiveRules() throws SQLException {
        String sql = "SELECT * FROM pricing_rules WHERE active = true ORDER BY priority ASC";
        List<PricingRule> rules = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                rules.add(new PricingRule(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("groovy_code"),
                    rs.getInt("priority"),
                    rs.getBoolean("active")
                ));
            }
        }
        return rules;
    }

    public List<PricingRule> getAll() throws SQLException {
        String sql = "SELECT * FROM pricing_rules ORDER BY priority ASC";
        List<PricingRule> rules = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                rules.add(new PricingRule(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getString("groovy_code"),
                    rs.getInt("priority"),
                    rs.getBoolean("active")
                ));
            }
        }
        return rules;
    }

    public PricingRule create(String name, String description, String groovyCode, int priority) throws SQLException {
        String sql = "INSERT INTO pricing_rules (name, description, groovy_code, priority, active) VALUES (?, ?, ?, ?, true) RETURNING id";
        PricingRule rule = null;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.setString(3, groovyCode);
            stmt.setInt(4, priority);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    rule = new PricingRule(rs.getInt("id"), name, description, groovyCode, priority, true);
                }
            }
        }
        return rule;
    }

    public PricingRule update(int id, String name, String description, String groovyCode, int priority, boolean active) throws SQLException {
        String sql = "UPDATE pricing_rules SET name = ?, description = ?, groovy_code = ?, priority = ?, active = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.setString(3, groovyCode);
            stmt.setInt(4, priority);
            stmt.setBoolean(5, active);
            stmt.setInt(6, id);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                return new PricingRule(id, name, description, groovyCode, priority, active);
            }
        }
        return null;
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM pricing_rules WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
}
