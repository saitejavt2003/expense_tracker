package com.expensetracker.app.service;

import com.expensetracker.app.entity.Category;
import com.expensetracker.app.repository.CategoryRepository;
import org.springframework.stereotype.Service;

@Service
public class CategorizationService {

    private final CategoryRepository categoryRepository;

    public CategorizationService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category categorize(String description) {
        String text = description.toLowerCase();

        if (text.contains("swiggy") || text.contains("zomato")) {
            return categoryRepository.findByName("FOOD").orElse(null);
        }
        if (text.contains("uber") || text.contains("ola")) {
            return categoryRepository.findByName("TRAVEL").orElse(null);
        }
        if (text.contains("amazon") || text.contains("flipkart")) {
            return categoryRepository.findByName("SHOPPING").orElse(null);
        }

        return categoryRepository.findByName("OTHERS").orElse(null);
    }
}
