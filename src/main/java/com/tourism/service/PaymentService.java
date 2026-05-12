package com.tourism.service;

import com.tourism.entity.PaymentRecord;
import com.tourism.entity.TourApplication;
import com.tourism.mapper.TourApplicationMapper;
import com.tourism.mapper.PaymentRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PaymentService {

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private TourApplicationMapper applicationMapper;

    public List<PaymentRecord> getAllPaymentRecords() {
        return paymentRecordMapper.findAll();
    }

    public List<PaymentRecord> getPaymentRecordsByApplicationId(Long applicationId) {
        return paymentRecordMapper.findByApplicationId(applicationId);
    }

    public List<PaymentRecord> getPaymentRecordsByDate(Date paymentDate) {
        return paymentRecordMapper.findByPaymentDate(paymentDate);
    }

    public List<PaymentRecord> getPaymentRecordsByDateRange(Date startDate, Date endDate) {
        return paymentRecordMapper.findByDateRange(startDate, endDate);
    }

    @Transactional
    public Map<String, Object> recordDeposit(Long applicationId, BigDecimal amount, String paymentMethod, Long operatorId, String remark) {
        Map<String, Object> result = new HashMap<>();

        TourApplication application = applicationMapper.findById(applicationId);
        if (application == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        if (application.getPaymentStatus().equals("订金已付") || application.getPaymentStatus().equals("余款已付") || application.getPaymentStatus().equals("已结清")) {
            result.put("success", false);
            result.put("message", "订金已支付完成");
            return result;
        }

        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setApplicationId(applicationId);
        paymentRecord.setPaymentType("订金");
        paymentRecord.setAmount(amount);
        paymentRecord.setPaymentDate(new Date());
        paymentRecord.setPaymentMethod(paymentMethod);
        paymentRecord.setOperatorId(operatorId);
        paymentRecord.setRemark(remark);

        int rows = paymentRecordMapper.insert(paymentRecord);

        if (rows > 0) {
            if (amount.compareTo(application.getDepositAmount()) >= 0) {
                applicationMapper.updatePaymentStatus(applicationId, "订金已付");
            } else {
                applicationMapper.updatePaymentStatus(applicationId, "部分订金");
            }

            if (application.getBalanceAmount().compareTo(BigDecimal.ZERO) == 0) {
                applicationMapper.updatePaymentStatus(applicationId, "已结清");
            }

            result.put("success", true);
            result.put("message", "订金记录成功");
            result.put("paymentRecord", paymentRecord);
        } else {
            result.put("success", false);
            result.put("message", "订金记录失败");
        }

        return result;
    }

    @Transactional
    public Map<String, Object> recordBalance(Long applicationId, BigDecimal amount, String paymentMethod, Long operatorId, String remark) {
        Map<String, Object> result = new HashMap<>();

        TourApplication application = applicationMapper.findById(applicationId);
        if (application == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        if (!application.getPaymentStatus().equals("订金已付") && !application.getPaymentStatus().equals("部分订金")) {
            result.put("success", false);
            result.put("message", "请先支付订金");
            return result;
        }

        List<PaymentRecord> existingPayments = paymentRecordMapper.findByApplicationId(applicationId);
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalDeposit = BigDecimal.ZERO;
        BigDecimal totalBalance = BigDecimal.ZERO;

        for (PaymentRecord p : existingPayments) {
            if ("订金".equals(p.getPaymentType())) {
                totalDeposit = totalDeposit.add(p.getAmount());
            }
        }
        totalBalance = application.getTotalAmount().subtract(totalDeposit);

        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setApplicationId(applicationId);
        paymentRecord.setPaymentType("余款");
        paymentRecord.setAmount(amount);
        paymentRecord.setPaymentDate(new Date());
        paymentRecord.setPaymentMethod(paymentMethod);
        paymentRecord.setOperatorId(operatorId);
        paymentRecord.setRemark(remark);

        int rows = paymentRecordMapper.insert(paymentRecord);

        if (rows > 0) {
            BigDecimal newTotalPaid = totalDeposit.add(amount);
            if (newTotalPaid.compareTo(application.getTotalAmount()) >= 0) {
                applicationMapper.updatePaymentStatus(applicationId, "已结清");
            } else {
                applicationMapper.updatePaymentStatus(applicationId, "余款已付");
            }

            result.put("success", true);
            result.put("message", "余款记录成功");
            result.put("paymentRecord", paymentRecord);
        } else {
            result.put("success", false);
            result.put("message", "余款记录失败");
        }

        return result;
    }
}
