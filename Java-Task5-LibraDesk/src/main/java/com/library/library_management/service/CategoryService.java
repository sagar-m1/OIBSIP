package com.library.library_management.service;

import com.library.library_management.entity.Category;
import com.library.library_management.exception.ResourceNotFoundException;
import com.library.library_management.repository.BookRepository;
import com.library.library_management.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    public CategoryService(CategoryRepository categoryRepository, BookRepository bookRepository) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    @Transactional
    public Category createCategory(Category input) {
        String name = normalizeName(input.getName());
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("A category named '" + name + "' already exists");
        }
        Category category = new Category(name, normalizeDescription(input.getDescription()));
        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateCategory(Long id, Category input) {
        Category existing = getCategoryById(id);
        String name = normalizeName(input.getName());
        if (!existing.getName().equalsIgnoreCase(name) && categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("A category named '" + name + "' already exists");
        }
        existing.setName(name);
        existing.setDescription(normalizeDescription(input.getDescription()));
        return categoryRepository.save(existing);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category existing = getCategoryById(id);
        if (bookRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("Cannot delete category '" + existing.getName()
                    + "' because one or more books are assigned to it");
        }
        categoryRepository.delete(existing);
    }

    private String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("Category name must be at most 100 characters");
        }
        return trimmed;
    }

    private String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        String trimmed = description.trim();
        if (trimmed.length() > 500) {
            throw new IllegalArgumentException("Description must be at most 500 characters");
        }
        return trimmed;
    }
}
