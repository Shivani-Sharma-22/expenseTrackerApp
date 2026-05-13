package com.spendsmart.analytics.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_financial_snapshots")
public class FinancialSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long snapshotId;

    private Long userId;
    private String period;
    private int year;

    @Column(name = "snapshot_month")
    private int month;

    private double totalIncome;
    private double totalExpenses;
    private double netSavings;
    private double savingsRate;

    private String topCategory;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
