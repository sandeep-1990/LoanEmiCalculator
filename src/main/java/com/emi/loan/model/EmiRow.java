package com.emi.loan.model;

import java.time.LocalDate;

public record EmiRow(
        int instlNum,
        LocalDate dueDate,
        double openingPrincipal,
        double instlAmount,
        double principal,
        double interest,
        double serviceTax,
        double closingPrincipal,
        double rate
) {}
