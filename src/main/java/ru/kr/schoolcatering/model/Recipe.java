package ru.kr.schoolcatering.model;

import java.time.LocalDateTime;

public class Recipe {
    private Long recipeId;
    private Long dishId;
    private Long productId;
    private Double quantityPerPortion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Recipe() {}

    public Recipe(Long recipeId, Long dishId, Long productId, Double quantityPerPortion) {
        this.recipeId = recipeId;
        this.dishId = dishId;
        this.productId = productId;
        this.quantityPerPortion = quantityPerPortion;
    }

    public Long getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(Long recipeId) {
        this.recipeId = recipeId;
    }

    public Long getDishId() {
        return dishId;
    }

    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Double getQuantityPerPortion() {
        return quantityPerPortion;
    }

    public void setQuantityPerPortion(Double quantityPerPortion) {
        this.quantityPerPortion = quantityPerPortion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
