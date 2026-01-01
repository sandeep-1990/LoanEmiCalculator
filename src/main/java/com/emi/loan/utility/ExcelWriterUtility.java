package com.emi.loan.utility;

import com.emi.loan.model.EmiRow;
import com.emi.loan.model.LoanSummary;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class ExcelWriterUtility {

    DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    String timestamp = LocalDateTime.now().format(formatter);

    public void write(LoanSummary summary, List<EmiRow> schedule) throws Exception {

        try (Workbook wb = new XSSFWorkbook()) {

            Sheet s1 = wb.createSheet("Amortization Schedule");
            Sheet s2 = wb.createSheet("Loan Summary");

            CreationHelper helper = wb.getCreationHelper();

            CellStyle money = wb.createCellStyle();
            money.setDataFormat(helper.createDataFormat().getFormat("₹#,##0.00"));

            CellStyle dateStyle = wb.createCellStyle();
            dateStyle.setDataFormat(helper.createDataFormat().getFormat("dd-MMM-yyyy"));

            // Schedule sheet
            Row header = s1.createRow(0);
            String[] cols = {"Instl Num","Due Date","Opening Principal"," Instl. Amount","Principal"," Interest","Service Tax"," Closing Principal","Rate"};

            for (int i = 0; i < cols.length; i++)
                header.createCell(i).setCellValue(cols[i]);

            for (int i = 0; i < schedule.size(); i++) {

                EmiRow r = schedule.get(i);
                Row row = s1.createRow(i + 1);

                // Instl Num
                row.createCell(0).setCellValue(r.instlNum());

                // Due Date
                Cell dateCell = row.createCell(1);
                Date due = Date.from(r.dueDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
                dateCell.setCellValue(due);
                dateCell.setCellStyle(dateStyle);

                // Opening Principal
                Cell op = row.createCell(2);
                op.setCellValue(r.openingPrincipal());
                op.setCellStyle(money);

                // Instl Amount
                Cell emiAmt = row.createCell(3);
                emiAmt.setCellValue(r.instlAmount());
                emiAmt.setCellStyle(money);

                // Principal
                Cell prin = row.createCell(4);
                prin.setCellValue(r.principal());
                prin.setCellStyle(money);

                // Interest
                Cell intCell = row.createCell(5);
                intCell.setCellValue(r.interest());
                intCell.setCellStyle(money);

                // Service Tax
                Cell tax = row.createCell(6);
                tax.setCellValue(r.serviceTax());
                tax.setCellStyle(money);

                // Closing Principal
                Cell cp = row.createCell(7);
                cp.setCellValue(r.closingPrincipal());
                cp.setCellStyle(money);

                // Rate
                row.createCell(8).setCellValue(r.rate() * 100);   // show % value
            }

            // Summary sheet
            Row summaryHeader = s2.createRow(0);

            String[] headers = {
                    "Customer Name",
                    "Loan Amount",
                    "Years",
                    "Total EMIs",
                    "Annual ROI (%)",
                    "Monthly ROI",
                    "EMI Amount",
                    "Total Payable Amount",
                    "Total Interest Amount"
            };

            for (int i = 0; i < headers.length; i++) {
                summaryHeader.createCell(i).setCellValue(headers[i]);
            }

            // Value row
            Row summaryData = s2.createRow(1);

            summaryData.createCell(0).setCellValue(summary.customerName());
            summaryData.createCell(1).setCellValue(summary.loanAmount());
            summaryData.createCell(2).setCellValue(summary.years());
            summaryData.createCell(3).setCellValue(summary.months());
            summaryData.createCell(4).setCellValue(summary.annualRate() * 100);
            summaryData.createCell(5).setCellValue(summary.monthlyRate());
            summaryData.createCell(6).setCellValue(summary.emi());
            summaryData.createCell(7).setCellValue(summary.totalPayable());
            summaryData.createCell(8).setCellValue(summary.totalInterest());

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                s2.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(s1.getSheetName()+"_"+summary.customerName()+"_"+ timestamp+".xlsx")) {
                wb.write(fos);
            }
        }
    }
}
