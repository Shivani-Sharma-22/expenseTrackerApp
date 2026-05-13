package com.spendsmart.income.service;

import com.spendsmart.income.entity.Income;
import com.spendsmart.income.repository.IncomeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IncomeServiceImplTest {

    private IncomeRepository repo;
    private IncomeServiceImpl service;

    @BeforeEach
    void setUp() {
        repo = mock(IncomeRepository.class);
        service = new IncomeServiceImpl();
        ReflectionTestUtils.setField(service, "repo", repo);
    }

    @Test
    void addIncomeSavesIncome() {
        Income income = income(1L, "Salary", 50000, "Job", LocalDate.of(2026, 5, 1));
        when(repo.save(any(Income.class))).thenReturn(income);

        Income saved = service.addIncome(income);

        assertThat(saved).isEqualTo(income);
        verify(repo).save(income);
    }

    @Test
    void getIncomeByIdReturnsExistingIncome() {
        Income income = income(1L, "Salary", 50000, "Job", LocalDate.of(2026, 5, 1));
        when(repo.findById(10L)).thenReturn(Optional.of(income));

        Income result = service.getIncomeById(10L);

        assertThat(result).isEqualTo(income);
    }

    @Test
    void getIncomeByIdThrowsWhenMissing() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getIncomeById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Income not found with id: 99");
    }

    @Test
    void getIncomesByUserDelegatesToRepository() {
        List<Income> incomes = List.of(
                income(1L, "Salary", 50000, "Job", LocalDate.of(2026, 5, 1)),
                income(1L, "Freelance", 12000, "Client", LocalDate.of(2026, 5, 3))
        );
        when(repo.findByUserId(1L)).thenReturn(incomes);

        List<Income> result = service.getIncomesByUser(1L);

        assertThat(result).isEqualTo(incomes);
        verify(repo).findByUserId(1L);
    }

    @Test
    void getIncomesBySourceDelegatesToRepository() {
        List<Income> incomes = List.of(income(1L, "Freelance", 12000, "Client", LocalDate.of(2026, 5, 3)));
        when(repo.findByUserIdAndSource(1L, "Client")).thenReturn(incomes);

        List<Income> result = service.getIncomesBySource(1L, "Client");

        assertThat(result).isEqualTo(incomes);
        verify(repo).findByUserIdAndSource(1L, "Client");
    }

    @Test
    void getIncomesByDateRangeDelegatesToRepository() {
        LocalDate start = LocalDate.of(2026, 5, 1);
        LocalDate end = LocalDate.of(2026, 5, 31);
        List<Income> incomes = List.of(income(1L, "Salary", 50000, "Job", start));
        when(repo.findByUserIdAndDateBetween(1L, start, end)).thenReturn(incomes);

        List<Income> result = service.getIncomesByDateRange(1L, start, end);

        assertThat(result).isEqualTo(incomes);
        verify(repo).findByUserIdAndDateBetween(1L, start, end);
    }

    @Test
    void getIncomesByMonthDelegatesToRepository() {
        List<Income> incomes = List.of(income(1L, "Salary", 50000, "Job", LocalDate.of(2026, 5, 1)));
        when(repo.findByUserIdAndMonth(1L, 5, 2026)).thenReturn(incomes);

        List<Income> result = service.getIncomesByMonth(1L, 5, 2026);

        assertThat(result).isEqualTo(incomes);
        verify(repo).findByUserIdAndMonth(1L, 5, 2026);
    }

    @Test
    void updateIncomeCopiesEditableFieldsAndSavesExistingIncome() {
        Income existing = income(1L, "Old Salary", 45000, "Old Job", LocalDate.of(2026, 4, 1));
        existing.setIncomeId(10L);
        Income updated = income(1L, "New Salary", 55000, "New Job", LocalDate.of(2026, 5, 1));
        updated.setCurrency("USD");
        updated.setNotes("promotion");
        updated.setRecurring(true);
        updated.setRecurrencePeriod("MONTHLY");
        updated.setCategoryId(22L);

        when(repo.findById(10L)).thenReturn(Optional.of(existing));
        when(repo.save(any(Income.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Income saved = service.updateIncome(10L, updated);

        assertThat(saved.getIncomeId()).isEqualTo(10L);
        assertThat(saved.getTitle()).isEqualTo("New Salary");
        assertThat(saved.getAmount()).isEqualTo(55000);
        assertThat(saved.getSource()).isEqualTo("New Job");
        assertThat(saved.getCurrency()).isEqualTo("USD");
        assertThat(saved.getDate()).isEqualTo(LocalDate.of(2026, 5, 1));
        assertThat(saved.getNotes()).isEqualTo("promotion");
        assertThat(saved.isRecurring()).isTrue();
        assertThat(saved.getRecurrencePeriod()).isEqualTo("MONTHLY");
        assertThat(saved.getCategoryId()).isEqualTo(22L);
        verify(repo).save(existing);
    }

    @Test
    void updateIncomeThrowsWhenMissing() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateIncome(99L, new Income()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Income not found with id: 99");
    }

    @Test
    void deleteIncomeDeletesExistingIncome() {
        Income income = income(1L, "Salary", 50000, "Job", LocalDate.of(2026, 5, 1));
        when(repo.findById(10L)).thenReturn(Optional.of(income));

        service.deleteIncome(10L);

        verify(repo).delete(income);
    }

    @Test
    void deleteIncomeThrowsWhenMissing() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteIncome(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Income not found with id: 99");
    }

    @Test
    void getTotalIncomeByUserReturnsRepositorySum() {
        when(repo.sumAmountByUserId(1L)).thenReturn(62000.0);

        Double total = service.getTotalIncomeByUser(1L);

        assertThat(total).isEqualTo(62000.0);
    }

    @Test
    void getTotalIncomeByUserReturnsZeroWhenRepositoryReturnsNull() {
        when(repo.sumAmountByUserId(1L)).thenReturn(null);

        Double total = service.getTotalIncomeByUser(1L);

        assertThat(total).isZero();
    }

    @Test
    void getTotalIncomeByMonthReturnsRepositorySum() {
        when(repo.sumAmountByUserIdAndMonth(1L, 5, 2026)).thenReturn(50000.0);

        Double total = service.getTotalIncomeByMonth(1L, 5, 2026);

        assertThat(total).isEqualTo(50000.0);
    }

    @Test
    void getTotalIncomeByMonthReturnsZeroWhenRepositoryReturnsNull() {
        when(repo.sumAmountByUserIdAndMonth(1L, 5, 2026)).thenReturn(null);

        Double total = service.getTotalIncomeByMonth(1L, 5, 2026);

        assertThat(total).isZero();
    }

    @Test
    void getRecurringIncomesDelegatesToRepository() {
        Income income = income(1L, "Salary", 50000, "Job", LocalDate.of(2026, 5, 1));
        income.setRecurring(true);
        when(repo.findByIsRecurring(true)).thenReturn(List.of(income));

        List<Income> recurring = service.getRecurringIncomes();

        assertThat(recurring).containsExactly(income);
        verify(repo).findByIsRecurring(true);
    }

    private Income income(Long userId, String title, double amount, String source, LocalDate date) {
        Income income = new Income();
        income.setUserId(userId);
        income.setTitle(title);
        income.setAmount(amount);
        income.setSource(source);
        income.setCurrency("INR");
        income.setDate(date);
        income.setNotes("notes");
        income.setCategoryId(1L);
        return income;
    }
}
