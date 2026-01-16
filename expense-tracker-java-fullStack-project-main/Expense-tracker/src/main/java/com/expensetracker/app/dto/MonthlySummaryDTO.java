package com.expensetracker.app.dto;

import java.util.List;

public class MonthlySummaryDTO {

    private Double totalExpense;
    private List<CategorySummaryDTO> categoryBreakdown;
    private String highestSpendingCategory;

    public MonthlySummaryDTO(
            Double totalExpense,
            List<CategorySummaryDTO> categoryBreakdown,
            String highestSpendingCategory
    ) {
        this.totalExpense = totalExpense;
        this.categoryBreakdown = categoryBreakdown;
        this.highestSpendingCategory = highestSpendingCategory;
    }

    public Double getTotalExpense() {
        return totalExpense;
    }

    public List<CategorySummaryDTO> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public String getHighestSpendingCategory() {
        return highestSpendingCategory;
    }
}
