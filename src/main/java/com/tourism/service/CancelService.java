package com.tourism.service;

import com.tourism.entity.CancelRecord;
import com.tourism.entity.PaymentRecord;
import com.tourism.entity.TourApplication;
import com.tourism.entity.TourGroup;
import com.tourism.mapper.TourApplicationMapper;
import com.tourism.mapper.CancelRecordMapper;
import com.tourism.mapper.PaymentRecordMapper;
import com.tourism.mapper.TourGroupMapper;
import com.tourism.util.CalculationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CancelService {

    @Autowired
    private CancelRecordMapper cancelRecordMapper;

    @Autowired
    private TourApplicationMapper applicationMapper;

    @Autowired
    private TourGroupMapper tourGroupMapper;

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    public List<CancelRecord> getAllCancelRecords() {
        return cancelRecordMapper.findAll();
    }

    public List<CancelRecord> getCancelRecordsByApplicationId(Long applicationId) {
        return cancelRecordMapper.findByApplicationId(applicationId);
    }

    @Transactional
    public Map<String, Object> partialCancel(Long applicationId, int cancelCount, BigDecimal serviceFee, BigDecimal refundAmount, Long operatorId, String remark) {
        Map<String, Object> result = new HashMap<>();

        TourApplication application = applicationMapper.findById(applicationId);
        if (application == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        if (!application.getApplicationStatus().equals("正常")) {
            result.put("success", false);
            result.put("message", "该申请已被取消");
            return result;
        }

        int totalPeople = application.getAdultCount() + application.getChildCount();
        if (cancelCount >= totalPeople) {
            result.put("success", false);
            result.put("message", "部分取消人数不能大于总人数");
            return result;
        }

        CancelRecord cancelRecord = new CancelRecord();
        cancelRecord.setApplicationId(applicationId);
        cancelRecord.setCancelDate(new Date());
        cancelRecord.setCancelType("部分");
        cancelRecord.setCancelCount(cancelCount);
        cancelRecord.setServiceFee(serviceFee);
        cancelRecord.setRefundAmount(refundAmount);
        cancelRecord.setOperatorId(operatorId);
        cancelRecord.setRemark(remark);

        int rows = cancelRecordMapper.insert(cancelRecord);

        if (rows > 0) {
            applicationMapper.updateApplicationStatus(applicationId, "部分取消");

            tourGroupMapper.updateEnrolledPeople(application.getGroupId(), -cancelCount);

            result.put("success", true);
            result.put("message", "部分取消成功");
            result.put("cancelRecord", cancelRecord);
        } else {
            result.put("success", false);
            result.put("message", "部分取消失败");
        }

        return result;
    }

    @Transactional
    public Map<String, Object> fullCancel(Long applicationId, Long operatorId, String remark) {
        Map<String, Object> result = new HashMap<>();

        TourApplication application = applicationMapper.findById(applicationId);
        if (application == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        if (!application.getApplicationStatus().equals("正常")) {
            result.put("success", false);
            result.put("message", "该申请已被取消");
            return result;
        }

        TourGroup tourGroup = tourGroupMapper.findById(application.getGroupId());
        Date departureDate = tourGroup.getDepartureDate();

        BigDecimal cancelRate = CalculationUtil.calculateCancelRate(new Date(), departureDate);

        List<PaymentRecord> payments = paymentRecordMapper.findByApplicationId(applicationId);
        BigDecimal totalPaid = BigDecimal.ZERO;
        for (PaymentRecord p : payments) {
            totalPaid = totalPaid.add(p.getAmount());
        }

        BigDecimal serviceFee = CalculationUtil.calculateServiceFee(totalPaid, cancelRate);
        BigDecimal refundAmount = CalculationUtil.calculateRefundAmount(totalPaid, serviceFee);

        CancelRecord cancelRecord = new CancelRecord();
        cancelRecord.setApplicationId(applicationId);
        cancelRecord.setCancelDate(new Date());
        cancelRecord.setCancelType("全部");
        cancelRecord.setCancelCount(application.getAdultCount() + application.getChildCount());
        cancelRecord.setServiceFee(serviceFee);
        cancelRecord.setRefundAmount(refundAmount);
        cancelRecord.setOperatorId(operatorId);
        cancelRecord.setRemark(remark);

        int rows = cancelRecordMapper.insert(cancelRecord);

        if (rows > 0) {
            applicationMapper.updateApplicationStatus(applicationId, "已取消");
            applicationMapper.updatePaymentStatus(applicationId, "已取消");

            tourGroupMapper.updateEnrolledPeople(application.getGroupId(), -(application.getAdultCount() + application.getChildCount()));

            result.put("success", true);
            result.put("message", "全部取消成功");
            result.put("cancelRecord", cancelRecord);
            result.put("cancelInfo", CalculationUtil.getCancelRateDescription(new Date()));
        } else {
            result.put("success", false);
            result.put("message", "全部取消失败");
        }

        return result;
    }

    public Map<String, Object> calculateCancelFee(Long applicationId, int cancelCount) {
        Map<String, Object> result = new HashMap<>();

        TourApplication application = applicationMapper.findById(applicationId);
        if (application == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        TourGroup tourGroup = tourGroupMapper.findById(application.getGroupId());
        Date departureDate = tourGroup.getDepartureDate();

        BigDecimal cancelRate = CalculationUtil.calculateCancelRate(new Date(), departureDate);

        List<PaymentRecord> payments = paymentRecordMapper.findByApplicationId(applicationId);
        BigDecimal totalPaid = BigDecimal.ZERO;
        for (PaymentRecord p : payments) {
            totalPaid = totalPaid.add(p.getAmount());
        }

        BigDecimal perPersonAmount = application.getTotalAmount().divide(new BigDecimal(application.getAdultCount() + application.getChildCount()), 2, BigDecimal.ROUND_HALF_UP);
        BigDecimal cancelAmount = perPersonAmount.multiply(new BigDecimal(cancelCount));
        BigDecimal serviceFee = cancelAmount.multiply(cancelRate).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal refundAmount = cancelAmount.subtract(serviceFee).setScale(2, BigDecimal.ROUND_HALF_UP);

        result.put("success", true);
        result.put("cancelRate", cancelRate.multiply(new BigDecimal("100")).toString() + "%");
        result.put("cancelAmount", cancelAmount);
        result.put("serviceFee", serviceFee);
        result.put("refundAmount", refundAmount);
        result.put("cancelInfo", CalculationUtil.getCancelRateDescription(new Date()));

        return result;
    }
}
