package com.pricingplatform.model;

public class Customer {
    private int id;
    private String name;
    private String segment;

    public Customer() {}

    public Customer(int id, String name, String segment) {
        this.id = id;
        this.name = name;
        this.segment = segment;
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

    public String getSegment() {
        return segment;
    }

    public void setSegment(String segment) {
        this.segment = segment;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", segment='" + segment + '\'' +
                '}';
    }
}
