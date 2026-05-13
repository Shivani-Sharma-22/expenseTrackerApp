package com.spendsmart.analytics.service;

import com.spendsmart.analytics.entity.FinancialSnapshot;
import com.spendsmart.analytics.repository.AnalyticsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnalyticsServiceImplTest {

    private AnalyticsRepository repo;
    private RestTemplate restTemplate;
    private AnalyticsServiceImpl service;

    @BeforeEach
    void setUp() {
        repo = mock(AnalyticsRepository.class);
        restTemplate = mock(RestTemplate.class);
        service = new AnalyticsServiceImpl(repo, restTemplate);
    }

    @Test
    void generateMonthlySnapshotBuildsSnapshotFromIncomeAndExpenseServices() {
        when(restTemplate.getForObject("http://INCOME-SERVICE/api/incomes/total/month?userId=10&month=4&year=2026", Double.class))
                .thenReturn(50000.0);
        when(restTemplate.getForObject("http://EXPENSE-SERVICE/api/expenses/user/10/total/month?month=4&year=2026", Double.class))
                .thenReturn(30000.0);
        when(repo.save(any(FinancialSnapshot.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FinancialSnapshot snapshot = service.generateMonthlySnapshot(10L, 2026, 4);

        assertThat(snapshot.getUserId()).isEqualTo(10L);
        assertThat(snapshot.getPeriod()).isEqualTo("MONTHLY");
        assertThat(snapshot.getYear()).isEqualTo(2026);
        assertThat(snapshot.getMonth()).isEqualTo(4);
        assertThat(snapshot.getTotalIncome()).isEqualTo(50000.0);
        assertThat(snapshot.getTotalExpenses()).isEqualTo(30000.0);
        assertThat(snapshot.getNetSavings()).isEqualTo(20000.0);
        assertThat(snapshot.getSavingsRate()).isEqualTo(40.0);
        assertThat(snapshot.getTopCategory()).isEqualTo("Shopping");
        assertThat(snapshot.getCreatedAt()).isNotNull();
        verify(repo).save(any(FinancialSnapshot.class));
    }

    @Test
    void getMonthlySummaryReturnsIncomeExpenseAndSavings() {
        FinancialSnapshot snapshot = snapshot(1L, 2026, 4, 50000, 30000, "Food", 40);
        when(repo.findByUserIdAndYearAndMonth(1L, 2026, 4)).thenReturn(Optional.of(snapshot));

        Map<String, Object> summary = service.getMonthlySummary(1L, 2026, 4);

        assertThat(summary).containsEntry("income", 50000.0);
        assertThat(summary).containsEntry("expense", 30000.0);
        assertThat(summary).containsEntry("savings", 20000.0);
    }

    @Test
    void getMonthlySummaryThrowsWhenSnapshotDoesNotExist() {
        when(repo.findByUserIdAndYearAndMonth(1L, 2026, 4)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMonthlySummary(1L, 2026, 4))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Snapshot not found");
    }

    @Test
    void getYearlySummaryAddsAllMonthlySnapshots() {
        when(repo.findByUserIdAndYear(1L, 2026)).thenReturn(List.of(
                snapshot(1L, 2026, 1, 10000, 4000, "Food", 60),
                snapshot(1L, 2026, 2, 20000, 9000, "Travel", 55)
        ));

        Map<String, Object> summary = service.getYearlySummary(1L, 2026);

        assertThat(summary).containsEntry("income", 30000.0);
        assertThat(summary).containsEntry("expense", 13000.0);
    }

    @Test
    void getExpenseBreakdownByCategoryConvertsRepositoryRowsToMap() {
        when(repo.sumExpensesByCategory(1L)).thenReturn(List.of(
                new Object[] {"Food", 12000.0},
                new Object[] {"Travel", 8000.0}
        ));

        Map<String, Double> breakdown = service.getExpenseBreakdownByCategory(1L);

        assertThat(breakdown).containsEntry("Food", 12000.0);
        assertThat(breakdown).containsEntry("Travel", 8000.0);
    }

    @Test
    void patchSnapshotUpdatesOnlyProvidedFields() {
        FinancialSnapshot snapshot = snapshot(1L, 2026, 4, 50000, 30000, "Food", 40);
        snapshot.setSnapshotId(99L);
        when(repo.findById(99L)).thenReturn(Optional.of(snapshot));
        when(repo.save(any(FinancialSnapshot.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FinancialSnapshot patched = service.patchSnapshot(99L, Map.of(
                "totalExpenses", 35000,
                "topCategory", "Shopping"
        ));

        assertThat(patched.getTotalIncome()).isEqualTo(50000.0);
        assertThat(patched.getTotalExpenses()).isEqualTo(35000.0);
        assertThat(patched.getTopCategory()).isEqualTo("Shopping");
        verify(repo).save(eq(snapshot));
    }

    @Test
    void deleteSnapshotDeletesExistingSnapshot() {
        when(repo.existsById(99L)).thenReturn(true);

        service.deleteSnapshot(99L);

        verify(repo).deleteById(99L);
    }

    private FinancialSnapshot snapshot(Long userId,
                                       int year,
                                       int month,
                                       double income,
                                       double expenses,
                                       String topCategory,
                                       double savingsRate) {
        FinancialSnapshot snapshot = new FinancialSnapshot();
        snapshot.setUserId(userId);
        snapshot.setPeriod("MONTHLY");
        snapshot.setYear(year);
        snapshot.setMonth(month);
        snapshot.setTotalIncome(income);
        snapshot.setTotalExpenses(expenses);
        snapshot.setNetSavings(income - expenses);
        snapshot.setSavingsRate(savingsRate);
        snapshot.setTopCategory(topCategory);
        return snapshot;
    }
}
