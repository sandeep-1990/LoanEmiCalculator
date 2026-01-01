package com.emi.loan.model;

public record LoanInput(String customerName,
                        double principal,
                        int years) {}
