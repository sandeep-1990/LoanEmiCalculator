package com.emi.loan;

import com.emi.loan.model.LoanInput;
import com.emi.loan.utility.EmiCalculatorUtility;
import com.emi.loan.utility.ExcelWriterUtility;
import com.emi.loan.utility.Validator;

import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Amount: ");
        double amount = Double.parseDouble(sc.nextLine());

        System.out.print("Tenure (years, default 1): ");
        String tenureInput = sc.nextLine();

        int years = Optional.ofNullable(tenureInput)
                .filter(s -> !s.isBlank())
                .map(Integer::parseInt)
                .orElse(1);

        // validations
        Validator.validate(name, n -> { if (n.isBlank()) throw new RuntimeException();}, "Name required");
        Validator.validate(amount, a -> { if (a <= 0) throw new RuntimeException();}, "Amount must be > 0");
        Validator.validate(years, y -> { if (y <= 0) throw new RuntimeException();}, "Years must be >= 1");

        LoanInput input = new LoanInput(name, amount, years);

        EmiCalculatorUtility service = new EmiCalculatorUtility();

        var summary = service.calculateSummary(input);
        var schedule = service.generateSchedule(summary);

        new ExcelWriterUtility().write(summary, schedule);

        System.out.println("Excel generated successfully ✔");
    }
}