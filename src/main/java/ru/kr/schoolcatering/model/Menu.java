package ru.kr.schoolcatering.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Menu {
    private Long menuId;
    private LocalDate menuDate;
    private Long mealTypeId;
    private Long dishId;
    private Long staffId;
    private Integer plannedQuantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Menu() {}

    public Menu(Long menuId, LocalDate menuDate, Long mealTypeId,
                Long dishId, Long staffId, Integer plannedQuantity) {
        this.menuId = menuId;
        this.menuDate = menuDate;
        this.mealTypeId = mealTypeId;
        this.dishId = dishId;
        this.staffId = staffId;
        this.plannedQuantity = plannedQuantity;
    }

    public Long getMenuId() {
        return menuId;
    }

    public void setMenuId(Long menuId) {
        this.menuId = menuId;
    }

    public LocalDate getMenuDate() {
        return menuDate;
    }

    public void setMenuDate(LocalDate menuDate) {
        this.menuDate = menuDate;
    }

    public Long getMealTypeId() {
        return mealTypeId;
    }

    public void setMealTypeId(Long mealTypeId) {
        this.mealTypeId = mealTypeId;
    }

    public Long getDishId() {
        return dishId;
    }

    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public Integer getPlannedQuantity() {
        return plannedQuantity;
    }

    public void setPlannedQuantity(Integer plannedQuantity) {
        this.plannedQuantity = plannedQuantity;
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
