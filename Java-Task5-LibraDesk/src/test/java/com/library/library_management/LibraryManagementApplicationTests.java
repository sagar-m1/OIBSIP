package com.library.library_management;

import com.library.library_management.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class LibraryManagementApplicationTests {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CommandLineRunner seedDefaultCategories;

    @Test
    void contextLoadsAndSeedsDefaultCategoriesIdempotently() throws Exception {
        long initialCount = categoryRepository.count();
        assertThat(initialCount).isGreaterThanOrEqualTo(12);

        // Running the initializer again must not duplicate categories
        seedDefaultCategories.run();
        assertThat(categoryRepository.count()).isEqualTo(initialCount);
    }
}
