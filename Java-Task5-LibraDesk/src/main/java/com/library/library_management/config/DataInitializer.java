package com.library.library_management.config;

import com.library.library_management.entity.Category;
import com.library.library_management.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDefaultCategories(CategoryRepository categories) {
        return args -> {
            List<Category> defaults = List.of(
                    new Category("Computer Science", "Programming, software engineering and computing."),
                    new Category("Programming", "Languages, frameworks and practical coding."),
                    new Category("Database Systems", "SQL, database design and data management."),
                    new Category("Artificial Intelligence", "AI, machine learning and data science."),
                    new Category("Mathematics", "Pure and applied mathematics."),
                    new Category("Science", "Physics, chemistry, biology and general science."),
                    new Category("Fiction", "Novels, short stories and literary fiction."),
                    new Category("Non-Fiction", "Biography, essays and real-world topics."),
                    new Category("History", "World history, culture and civilisation."),
                    new Category("Business", "Management, entrepreneurship and finance."),
                    new Category("Competitive Exams", "Exam preparation and reference material."),
                    new Category("Other", "Books that do not fit another category.")
            );

            for (Category category : defaults) {
                if (!categories.existsByNameIgnoreCase(category.getName())) {
                    categories.save(category);
                }
            }
        };
    }
}
