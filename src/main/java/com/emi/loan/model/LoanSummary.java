package com.emi.loan.model;

public record LoanSummary(
        String customerName,
        double loanAmount,
        int years,
        int months,
        double emi,
        double annualRate,
        double monthlyRate,
        double totalPayable,
        double totalInterest
) {}
