package ru.kr.schoolcatering.model;

import java.time.LocalDateTime;

public class MealType {
    private Long mealTypeId;
    private String typeName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MealType() {}

    public MealType(Long mealTypeId, String typeName) {
        this.mealTypeId = mealTypeId;
        this.typeName = typeName;
    }

    public Long getMealTypeId() {
        return mealTypeId;
    }

    public void setMealTypeId(Long mealTypeId) {
        this.mealTypeId = mealTypeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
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
