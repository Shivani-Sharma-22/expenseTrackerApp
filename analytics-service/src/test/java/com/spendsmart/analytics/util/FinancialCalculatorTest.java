package com.spendsmart.analytics.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FinancialCalculatorTest {

    @Test
    void calculateSavingsRateReturnsPercentageOfIncomeSaved() {
        double savingsRate = FinancialCalculator.calculateSavingsRate(50000, 30000);

        assertThat(savingsRate).isEqualTo(40.0);
    }

    @Test
    void calculateSavingsRateReturnsZeroWhenIncomeIsZero() {
        assertThat(FinancialCalculator.calculateSavingsRate(0, 30000)).isZero();
    }

    @Test
    void calculateExpenseRatioReturnsExpensePercentageOfIncome() {
        double expenseRatio = FinancialCalculator.calculateExpenseRatio(50000, 30000);

        assertThat(expenseRatio).isEqualTo(60.0);
    }

    @Test
    void getHealthStatusMapsScoreToStatus() {
        assertThat(FinancialCalculator.getHealthStatus(80)).isEqualTo("GOOD");
        assertThat(FinancialCalculator.getHealthStatus(60)).isEqualTo("AVERAGE");
        assertThat(FinancialCalculator.getHealthStatus(40)).isEqualTo("POOR");
    }

    @Test
    void forecastSpendingUsesTrailingAverageAndMomentum() {
        double forecast = FinancialCalculator.forecastSpending(new double[] {1000, 1200, 1600});

        assertThat(forecast).isEqualTo(1386.6666666666667);
    }

    @Test
    void forecastSpendingReturnsZeroWhenLessThanThreeMonthsProvided() {
        assertThat(FinancialCalculator.forecastSpending(new double[] {1000, 1200})).isZero();
    }
}
