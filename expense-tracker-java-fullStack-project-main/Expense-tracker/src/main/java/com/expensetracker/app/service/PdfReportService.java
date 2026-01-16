package com.expensetracker.app.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.expensetracker.app.entity.Expense;
import com.expensetracker.app.entity.User;
import com.expensetracker.app.repository.ExpenseRepository;
import com.expensetracker.app.repository.UserRepository;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;

@Service
public class PdfReportService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public PdfReportService(ExpenseRepository expenseRepository,
                            UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    // ✅ THIS METHOD FIXES YOUR ERROR (line 121)
    public ByteArrayInputStream generateMonthlyReport(
            UserDetails userDetails,
            int year,
            int month) {

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Expense> expenses =
                expenseRepository.findByUserIdAndExpenseDateBetween(
                        user.getId(), start, end);

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // ✅ HEADER
            document.add(new Paragraph("Smart Expense Tracker - Monthly Report")
                    .setBold()
                    .setFontSize(16));

            document.add(new Paragraph("Name: " + user.getName()));
            document.add(new Paragraph("Email: " + user.getEmail()));
            document.add(new Paragraph("Month: " + month + " / " + year));
            document.add(new Paragraph("--------------------------------------------------"));

            // ✅ TABLE
            Table table = new Table(4);
            table.addCell("Date");
            table.addCell("Description");
            table.addCell("Category");
            table.addCell("Amount");

            double total = 0;

            for (Expense e : expenses) {
                table.addCell(String.valueOf(e.getExpenseDate()));
                table.addCell(e.getDescription());
                table.addCell(e.getCategory() != null ? e.getCategory().getName() : "N/A");
                table.addCell(String.valueOf(e.getAmount()));
                total += e.getAmount();
            }

            document.add(table);

            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph("Total Expense: ₹ " + total)
                    .setBold()
                    .setFontSize(14));

            document.close();

            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }
}
