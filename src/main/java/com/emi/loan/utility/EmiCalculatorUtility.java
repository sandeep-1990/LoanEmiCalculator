package com.emi.loan.utility;

import com.emi.loan.model.EmiRow;
import com.emi.loan.model.LoanInput;
import com.emi.loan.model.LoanSummary;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

public class EmiCalculatorUtility {

    private static final double ANNUAL_RATE = 0.15;

    public LoanSummary calculateSummary(LoanInput input) {

        int months = input.years() * 12;
        double monthlyRate = ANNUAL_RATE / 12;

        double emi =
                (input.principal() * monthlyRate * Math.pow(1 + monthlyRate, months)) /
                        (Math.pow(1 + monthlyRate, months) - 1);

        double totalPayable = emi * months;
        double totalInterest = totalPayable - input.principal();

        return new LoanSummary(
                input.customerName(),
                RoundUtil.roundTo2(input.principal()),
                input.years(),
                months,
                RoundUtil.roundTo2(emi),
                ANNUAL_RATE,
                RoundUtil.roundTo2(monthlyRate),
                RoundUtil.roundTo2(totalPayable),
                RoundUtil.roundTo2(totalInterest)
        );
    }

    public List<EmiRow> generateSchedule(LoanSummary summary) {

        List<EmiRow> rows = new ArrayList<>();

        double balance = summary.loanAmount();
        double emi = summary.emi();
        double serviceTaxRate = 0.18;
        LocalDate dueDate = nextDueDateOn5th.apply(LocalDate.now());
        for (int month = 1; month <= summary.months(); month++) {

            double interest = RoundUtil.roundTo2(balance * summary.monthlyRate());
            double principalComponent = RoundUtil.roundTo2(emi - interest);
            double closing = RoundUtil.roundTo2(balance - principalComponent);
            double serviceTax = RoundUtil.roundTo2(interest * serviceTaxRate);

            if (month == summary.months()) {

                principalComponent = RoundUtil.roundTo2(balance);
                emi = RoundUtil.roundTo2(principalComponent + interest);
                closing = 0.00;
            }

            rows.add(new EmiRow(
                    month,
                    dueDate,
                    RoundUtil.roundTo2(balance),
                    RoundUtil.roundTo2(emi),
                    principalComponent,
                    interest,
                    serviceTax,
                    closing,
                    summary.annualRate()
            ));
            dueDate = dueDate.plusMonths(1);
            balance = closing;
        }

        return rows;
    }

    public static final Function<LocalDate, LocalDate> nextDueDateOn5th =
            today -> {
                LocalDate candidate = today.withDayOfMonth(5);
                return candidate.isBefore(today)
                        ? candidate.plusMonths(1)
                        : candidate;
            };
}
