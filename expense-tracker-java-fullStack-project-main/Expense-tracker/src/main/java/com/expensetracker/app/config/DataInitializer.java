package com.expensetracker.app.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.expensetracker.app.entity.Category;
import com.expensetracker.app.entity.User;
import com.expensetracker.app.repository.CategoryRepository;
import com.expensetracker.app.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(CategoryRepository categoryRepository,
    		UserRepository userRepository) {
        return args -> {

            List<String> defaultCategories = List.of(
                    "FOOD",
                    "TRAVEL",
                    "SHOPPING",
                    "BILLS",
                    "ENTERTAINMENT",
                    "HEALTH",
                    "OTHERS"
            );

            for (String name : defaultCategories) {
                categoryRepository.findByName(name)
                        .orElseGet(() -> {
                            Category category = new Category();
                            category.setName(name);
                            return categoryRepository.save(category);
                        });
            }
            
            userRepository.findByEmail("test@expensetracker.com")
            .orElseGet(() -> {
                User user = new User();
                user.setName("Test User");
                user.setEmail("test@expensetracker.com");
                user.setPassword("test123"); // plain for now
                return userRepository.save(user);
            });
        };
    }
}
