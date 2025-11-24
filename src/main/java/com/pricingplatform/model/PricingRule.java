package com.pricingplatform.model;

public class PricingRule {
    private int id;
    private String name;
    private String description;
    private String groovyCode;
    private int priority;
    private boolean active;

    public PricingRule() {}

    public PricingRule(int id, String name, String description, String groovyCode, int priority, boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.groovyCode = groovyCode;
        this.priority = priority;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGroovyCode() {
        return groovyCode;
    }

    public void setGroovyCode(String groovyCode) {
        this.groovyCode = groovyCode;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "PricingRule{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", priority=" + priority +
                ", active=" + active +
                '}';
    }
}
