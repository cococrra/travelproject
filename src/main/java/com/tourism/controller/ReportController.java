package com.tourism.controller;

import com.tourism.entity.PaymentRecord;
import com.tourism.entity.TourApplication;
import com.tourism.service.ApplicationService;
import com.tourism.service.PaymentService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin
public class ReportController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ApplicationService applicationService;

    @GetMapping("/daily-payments")
    public Map<String, Object> getDailyPayments(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        Map<String, Object> result = new HashMap<>();

        List<PaymentRecord> payments = paymentService.getPaymentRecordsByDate(date);

        double totalDeposit = 0;
        double totalBalance = 0;
        double totalAmount = 0;

        for (PaymentRecord p : payments) {
            totalAmount += p.getAmount().doubleValue();
            if ("订金".equals(p.getPaymentType())) {
                totalDeposit += p.getAmount().doubleValue();
            } else if ("余款".equals(p.getPaymentType())) {
                totalBalance += p.getAmount().doubleValue();
            }
        }

        result.put("success", true);
        result.put("date", date);
        result.put("payments", payments);
        result.put("totalDeposit", totalDeposit);
        result.put("totalBalance", totalBalance);
        result.put("totalAmount", totalAmount);
        result.put("count", payments.size());

        return result;
    }

    @GetMapping("/date-range")
    public Map<String, Object> getPaymentsByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        Map<String, Object> result = new HashMap<>();

        List<PaymentRecord> payments = paymentService.getPaymentRecordsByDateRange(startDate, endDate);

        double totalDeposit = 0;
        double totalBalance = 0;
        double totalAmount = 0;

        for (PaymentRecord p : payments) {
            totalAmount += p.getAmount().doubleValue();
            if ("订金".equals(p.getPaymentType())) {
                totalDeposit += p.getAmount().doubleValue();
            } else if ("余款".equals(p.getPaymentType())) {
                totalBalance += p.getAmount().doubleValue();
            }
        }

        result.put("success", true);
        result.put("startDate", startDate);
        result.put("endDate", endDate);
        result.put("payments", payments);
        result.put("totalDeposit", totalDeposit);
        result.put("totalBalance", totalBalance);
        result.put("totalAmount", totalAmount);
        result.put("count", payments.size());

        return result;
    }

    @GetMapping("/export")
    public void exportPayments(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
            HttpServletResponse response) {
        try {
            List<PaymentRecord> payments = paymentService.getPaymentRecordsByDateRange(startDate, endDate);

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("支付记录");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            String[] headers = {"支付记录ID", "申请ID", "支付类型", "金额", "支付日期", "支付方式", "操作人", "备注"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            int rowNum = 1;
            for (PaymentRecord p : payments) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(p.getId());
                row.createCell(1).setCellValue(p.getApplicationId());
                row.createCell(2).setCellValue(p.getPaymentType());
                row.createCell(3).setCellValue(p.getAmount().doubleValue());
                row.createCell(4).setCellValue(sdf.format(p.getPaymentDate()));
                row.createCell(5).setCellValue(p.getPaymentMethod());
                row.createCell(6).setCellValue(p.getOperatorName() != null ? p.getOperatorName() : "");
                row.createCell(7).setCellValue(p.getRemark() != null ? p.getRemark() : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            String fileName = URLEncoder.encode("支付记录_" + sdf.format(startDate) + "_" + sdf.format(endDate), "UTF-8");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();
            outputStream.close();
            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        Map<String, Object> result = new HashMap<>();

        List<TourApplication> allApplications = applicationService.getAllApplications();

        int totalApplications = allApplications.size();
        int normalCount = 0;
        int partialCancelCount = 0;
        int cancelledCount = 0;
        int unpaidDepositCount = 0;
        int paidDepositCount = 0;
        int paidInFullCount = 0;

        double totalDeposit = 0;
        double totalBalance = 0;

        for (TourApplication app : allApplications) {
            String status = app.getApplicationStatus();
            if ("正常".equals(status)) {
                normalCount++;
            } else if ("部分取消".equals(status)) {
                partialCancelCount++;
            } else if ("已取消".equals(status)) {
                cancelledCount++;
            }

            String paymentStatus = app.getPaymentStatus();
            if ("未付订金".equals(paymentStatus)) {
                unpaidDepositCount++;
            } else if ("订金已付".equals(paymentStatus) || "部分订金".equals(paymentStatus)) {
                paidDepositCount++;
            } else if ("余款已付".equals(paymentStatus) || "已结清".equals(paymentStatus)) {
                paidInFullCount++;
            }

            totalDeposit += app.getDepositAmount().doubleValue();
            totalBalance += app.getBalanceAmount().doubleValue();
        }

        result.put("success", true);
        result.put("totalApplications", totalApplications);
        result.put("normalCount", normalCount);
        result.put("partialCancelCount", partialCancelCount);
        result.put("cancelledCount", cancelledCount);
        result.put("unpaidDepositCount", unpaidDepositCount);
        result.put("paidDepositCount", paidDepositCount);
        result.put("paidInFullCount", paidInFullCount);
        result.put("totalDeposit", totalDeposit);
        result.put("totalBalance", totalBalance);

        return result;
    }
}
