package com.expensetracker.app.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.expensetracker.app.dto.ExpenseRequestDTO;
import com.expensetracker.app.dto.ExpenseUpdateDTO;
import com.expensetracker.app.dto.MonthlySummaryDTO;
import com.expensetracker.app.entity.Expense;
import com.expensetracker.app.service.ExpenseService;
import com.expensetracker.app.service.PdfReportService;

import jakarta.validation.Valid;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final PdfReportService pdfReportService;

    public ExpenseController(ExpenseService expenseService,
                             PdfReportService pdfReportService) {
        this.expenseService = expenseService;
        this.pdfReportService = pdfReportService;
    }

    // ✅ ADD EXPENSE (JWT Protected)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Expense addExpense(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ExpenseRequestDTO dto) {

        return expenseService.addExpense(userDetails, dto);
    }

    // ✅ UPDATE EXPENSE (JWT Protected)
    @PutMapping("/{id}")
    public Expense updateExpense(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody ExpenseUpdateDTO dto) {

        return expenseService.updateExpense(userDetails, id, dto);
    }

    // ✅ DELETE EXPENSE (JWT Protected)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExpense(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        expenseService.deleteExpense(userDetails, id);
        return ResponseEntity.ok("Expense deleted successfully");
    }

    // ✅ GET ALL EXPENSES OF LOGGED-IN USER
    @GetMapping
    public List<Expense> getAllExpenses(
            @AuthenticationPrincipal UserDetails userDetails) {

        return expenseService.getAllExpenses(userDetails);
    }

    // ❌ Removed: getExpensesByDateRange (because repo method missing)
    // If you want this feature, tell me and I’ll add it properly.

    // ❌ Removed: getExpensesByCategory (because it is not user-specific now)
    // If you want, I will add "findByUserIdAndCategoryId" also.

    // ✅ GET EXPENSES BY MONTH (USER SPECIFIC)
    @GetMapping("/by-month")
    public List<Expense> getExpensesByMonth(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam int year,
            @RequestParam int month) {

        return expenseService.getExpensesByMonth(userDetails, year, month);
    }

    // ✅ MONTHLY ANALYTICS
    @GetMapping("/analytics/monthly")
    public MonthlySummaryDTO getMonthlyAnalytics(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam int year,
            @RequestParam int month) {

        return expenseService.getMonthlySummary(userDetails, year, month);
    }

    // ✅ EXPORT MONTHLY PDF (JWT Protected)
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportMonthlyPdf(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam int year,
            @RequestParam int month) throws IOException {

        ByteArrayInputStream pdf =
                pdfReportService.generateMonthlyReport(userDetails, year, month);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition",
                "attachment; filename=expense-report-" + year + "-" + month + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf.readAllBytes());
    }
}
