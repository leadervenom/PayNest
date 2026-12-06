package com.paynest.paynest.donation.model;

import java.math.BigDecimal;

public class Charity {

    private Long id;
    private String name;
    private String description;
    private String category;
    private BigDecimal targetAmount;
    private boolean active;

    public Charity() {
    }

    public Charity(Long id, String name,
                   String description, String category,
                   BigDecimal targetAmount, boolean active) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.targetAmount = targetAmount;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(BigDecimal targetAmount) {
        this.targetAmount = targetAmount;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}