package com.spendsmart.category.service;

import com.spendsmart.category.entity.Category;
import com.spendsmart.category.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoryServiceImplTest {

    private CategoryRepository catRepo;
    private CategoryServiceImpl service;

    @BeforeEach
    void setUp() {
        catRepo = mock(CategoryRepository.class);
        service = new CategoryServiceImpl(catRepo);
    }

    @Test
    void createCategorySetsCreatedAtWhenMissing() {
        Category category = new Category();
        category.setUserId(1L);
        category.setName("Travel");
        category.setType("EXPENSE");
        category.setCreatedAt(null);

        when(catRepo.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Category saved = service.createCategory(category);

        assertThat(saved.getCreatedAt()).isEqualTo(LocalDate.now());
        verify(catRepo).save(category);
    }

    @Test
    void createCategoryKeepsExistingCreatedAt() {
        LocalDate createdAt = LocalDate.of(2026, 1, 15);
        Category category = new Category(1L, "Salary", "INCOME", "cash", "#2ECC71", 0.0, false);
        category.setCreatedAt(createdAt);

        when(catRepo.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Category saved = service.createCategory(category);

        assertThat(saved.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void getByUserIdDelegatesToRepository() {
        List<Category> categories = List.of(
                new Category(1L, "Food", "EXPENSE", "food", "#FF6B6B", 1000, false),
                new Category(1L, "Salary", "INCOME", "salary", "#2ECC71", 0, false)
        );
        when(catRepo.findByUserId(1L)).thenReturn(categories);

        List<Category> result = service.getByUserId(1L);

        assertThat(result).isEqualTo(categories);
        verify(catRepo).findByUserId(1L);
    }

    @Test
    void getByUserAndTypeDelegatesToRepository() {
        List<Category> expenseCategories = List.of(
                new Category(1L, "Food", "EXPENSE", "food", "#FF6B6B", 1000, false)
        );
        when(catRepo.findByUserIdAndType(1L, "EXPENSE")).thenReturn(expenseCategories);

        List<Category> result = service.getByUserAndType(1L, "EXPENSE");

        assertThat(result).isEqualTo(expenseCategories);
        verify(catRepo).findByUserIdAndType(1L, "EXPENSE");
    }

    @Test
    void updateCategoryChangesEditableFields() {
        Category existing = new Category(1L, "Food", "EXPENSE", "food", "#FF6B6B", 1000, false);
        existing.setCategoryId(10L);
        Category updated = new Category(1L, "Groceries", "EXPENSE", "cart", "#45B7D1", 2500, false);

        when(catRepo.findByCategoryId(10L)).thenReturn(Optional.of(existing));
        when(catRepo.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Category saved = service.updateCategory(10L, updated);

        assertThat(saved.getName()).isEqualTo("Groceries");
        assertThat(saved.getType()).isEqualTo("EXPENSE");
        assertThat(saved.getIcon()).isEqualTo("cart");
        assertThat(saved.getColorCode()).isEqualTo("#45B7D1");
        assertThat(saved.getBudgetLimit()).isEqualTo(2500);
        verify(catRepo).save(existing);
    }

    @Test
    void updateCategoryThrowsWhenCategoryDoesNotExist() {
        when(catRepo.findByCategoryId(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateCategory(404L, new Category()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Category not found with id: 404");
    }

    @Test
    void initDefaultCategoriesCreatesExpenseAndIncomeDefaultsForUser() {
        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);

        service.initDefaultCategories(7L);

        verify(catRepo, org.mockito.Mockito.times(11)).save(captor.capture());
        List<Category> savedCategories = captor.getAllValues();

        assertThat(savedCategories).allSatisfy(category -> {
            assertThat(category.getUserId()).isEqualTo(7L);
            assertThat(category.isDefault()).isTrue();
            assertThat(category.getBudgetLimit()).isZero();
            assertThat(category.getCreatedAt()).isEqualTo(LocalDate.now());
        });
        assertThat(savedCategories).filteredOn(category -> category.getType().equals("EXPENSE")).hasSize(7);
        assertThat(savedCategories).filteredOn(category -> category.getType().equals("INCOME")).hasSize(4);
        assertThat(savedCategories).extracting(Category::getName)
                .contains("Food", "Transport", "Bills", "Health", "Entertainment", "Shopping", "Education",
                        "Salary", "Freelance", "Investment", "Gift");
    }

    @Test
    void setCategoryBudgetUpdatesAndSavesCategory() {
        Category category = new Category(1L, "Bills", "EXPENSE", "bill", "#45B7D1", 1000, false);
        category.setCategoryId(20L);
        when(catRepo.findByCategoryId(20L)).thenReturn(Optional.of(category));

        service.setCategoryBudget(20L, 3000);

        assertThat(category.getBudgetLimit()).isEqualTo(3000);
        verify(catRepo).save(category);
    }

    @Test
    void setCategoryBudgetThrowsWhenCategoryDoesNotExist() {
        when(catRepo.findByCategoryId(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.setCategoryBudget(404L, 3000))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Category not found");
    }

    @Test
    void deleteCategoryDeletesByCategoryId() {
        service.deleteCategory(30L);

        verify(catRepo).deleteByCategoryId(30L);
    }

    @Test
    void getCategoryCountDelegatesToRepository() {
        when(catRepo.countByUserId(1L)).thenReturn(5);

        int count = service.getCategoryCount(1L);

        assertThat(count).isEqualTo(5);
        verify(catRepo).countByUserId(1L);
    }
}
