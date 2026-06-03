package ru.kr.schoolcatering.model;

import java.time.LocalDateTime;

public class Account {
    private Long accountId;
    private Long studentId;
    private Double balance;
    private LocalDateTime createdAt;

    public Account() {}

    public Account(Long accountId, Long studentId, Double balance, LocalDateTime lastUpdated) {
        this.accountId = accountId;
        this.studentId = studentId;
        this.balance = balance;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
