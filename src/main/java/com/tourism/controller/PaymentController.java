package com.tourism.controller;

import com.tourism.entity.PaymentRecord;
import com.tourism.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping
    public List<PaymentRecord> getAllPaymentRecords() {
        return paymentService.getAllPaymentRecords();
    }

    @GetMapping("/application/{applicationId}")
    public List<PaymentRecord> getPaymentRecordsByApplicationId(@PathVariable Long applicationId) {
        return paymentService.getPaymentRecordsByApplicationId(applicationId);
    }

    @GetMapping("/date/{paymentDate}")
    public List<PaymentRecord> getPaymentRecordsByDate(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date paymentDate) {
        return paymentService.getPaymentRecordsByDate(paymentDate);
    }

    @GetMapping("/date-range")
    public List<PaymentRecord> getPaymentRecordsByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        return paymentService.getPaymentRecordsByDateRange(startDate, endDate);
    }

    @PostMapping("/deposit/{applicationId}")
    public Map<String, Object> recordDeposit(
            @PathVariable Long applicationId,
            @RequestParam BigDecimal amount,
            @RequestParam String paymentMethod,
            @RequestParam Long operatorId,
            @RequestParam(required = false) String remark) {
        return paymentService.recordDeposit(applicationId, amount, paymentMethod, operatorId, remark);
    }

    @PostMapping("/balance/{applicationId}")
    public Map<String, Object> recordBalance(
            @PathVariable Long applicationId,
            @RequestParam BigDecimal amount,
            @RequestParam String paymentMethod,
            @RequestParam Long operatorId,
            @RequestParam(required = false) String remark) {
        return paymentService.recordBalance(applicationId, amount, paymentMethod, operatorId, remark);
    }
}
