package com.expensetracker.app.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.expensetracker.app.dto.CategorySummaryDTO;
import com.expensetracker.app.dto.ExpenseRequestDTO;
import com.expensetracker.app.dto.ExpenseUpdateDTO;
import com.expensetracker.app.dto.MonthlySummaryDTO;
import com.expensetracker.app.entity.Category;
import com.expensetracker.app.entity.Expense;
import com.expensetracker.app.entity.User;
import com.expensetracker.app.repository.CategoryRepository;
import com.expensetracker.app.repository.ExpenseRepository;
import com.expensetracker.app.repository.UserRepository;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategorizationService categorizationService;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            CategorizationService categorizationService,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {

        this.expenseRepository = expenseRepository;
        this.categorizationService = categorizationService;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // ✅ Get current logged-in user from JWT (email stored in token)
    private User getLoggedInUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ✅ Monthly Summary (Total + Category Wise + Highest Category)
    public MonthlySummaryDTO getMonthlySummary(UserDetails userDetails, int year, int month) {

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        // 🔥 This summary is global in your repository query right now (no user filter)
        // If you want per-user summary, I can update repository queries too.
        Double totalExpense = expenseRepository.getTotalExpenseBetweenDates(start, end);

        List<Object[]> rawData = expenseRepository.getCategoryWiseExpense(start, end);

        List<CategorySummaryDTO> categorySummaries = rawData.stream()
                .map(obj -> new CategorySummaryDTO(
                        (String) obj[0],
                        ((Number) obj[1]).doubleValue()
                ))
                .toList();

        String highestCategory = categorySummaries.stream()
                .max(Comparator.comparing(CategorySummaryDTO::getTotal))
                .map(CategorySummaryDTO::getCategory)
                .orElse("N/A");

        return new MonthlySummaryDTO(totalExpense, categorySummaries, highestCategory);
    }

    // ✅ Get expenses by month for logged-in user
    public List<Expense> getExpensesByMonth(UserDetails userDetails, int year, int month) {

        User user = getLoggedInUser(userDetails);

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        return expenseRepository.findByUserIdAndExpenseDateBetween(user.getId(), start, end);
    }

    // ✅ Get all expenses of logged-in user
    public List<Expense> getAllExpenses(UserDetails userDetails) {
        User user = getLoggedInUser(userDetails);
        return expenseRepository.findByUserId(user.getId());
    }

    // ✅ Add expense for logged-in user
    public Expense addExpense(UserDetails userDetails, ExpenseRequestDTO dto) {

        User user = getLoggedInUser(userDetails);

        Category category = categorizationService.categorize(dto.getDescription());

        Expense expense = new Expense();
        expense.setAmount(dto.getAmount());
        expense.setDescription(dto.getDescription());
        expense.setExpenseDate(dto.getExpenseDate());
        expense.setCategory(category);
        expense.setUser(user);
        expense.setAutoCategorized(true);
        expense.setLastModified(LocalDate.now());

        return expenseRepository.save(expense);
    }

    // ✅ Delete expense (only if belongs to logged-in user)
    public void deleteExpense(UserDetails userDetails, Long id) {

        User user = getLoggedInUser(userDetails);

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized delete attempt");
        }

        expenseRepository.delete(expense);
    }

    // ✅ Update expense (only if belongs to logged-in user)
    public Expense updateExpense(UserDetails userDetails, Long expenseId, ExpenseUpdateDTO dto) {

        User user = getLoggedInUser(userDetails);

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized update attempt");
        }

        boolean descriptionChanged = false;
        boolean categoryManuallyChanged = false;

        if (dto.getAmount() != null) {
            expense.setAmount(dto.getAmount());
        }

        if (dto.getExpenseDate() != null) {
            expense.setExpenseDate(dto.getExpenseDate());
        }

        if (dto.getDescription() != null &&
                !dto.getDescription().equals(expense.getDescription())) {

            expense.setDescription(dto.getDescription());
            descriptionChanged = true;
        }

        // ✅ Manual category override
        if (dto.getCategoryId() != null) {
            Category newCategory = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));

            if (!newCategory.getId().equals(expense.getCategory().getId())) {
                expense.setCategory(newCategory);
                expense.setAutoCategorized(false);
                categoryManuallyChanged = true;
            }
        }

        // ✅ Re-auto categorize if description changed and category not manually changed
        if (descriptionChanged && !categoryManuallyChanged) {
            Category autoCategory = categorizationService.categorize(expense.getDescription());
            expense.setCategory(autoCategory);
            expense.setAutoCategorized(true);
        }

        expense.setLastModified(LocalDate.now());

        return expenseRepository.save(expense);
    }
}
