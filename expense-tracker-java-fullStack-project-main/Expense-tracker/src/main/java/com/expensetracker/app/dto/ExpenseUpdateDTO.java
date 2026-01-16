package com.expensetracker.app.dto;

import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public class ExpenseUpdateDTO {

    @Positive
    private Double amount;

    private String description;

    private LocalDate expenseDate;

    private Long categoryId; // optional (manual override)

    // getters & setters
    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
