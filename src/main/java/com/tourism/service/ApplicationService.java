package com.tourism.service;

import com.tourism.entity.TourApplication;
import com.tourism.entity.TourGroup;
import com.tourism.mapper.TourApplicationMapper;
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
public class ApplicationService {

    @Autowired
    private TourApplicationMapper applicationMapper;

    @Autowired
    private TourGroupMapper tourGroupMapper;

    public List<TourApplication> getAllApplications() {
        return applicationMapper.findAll();
    }

    public TourApplication getApplicationById(Long id) {
        return applicationMapper.findById(id);
    }

    public List<TourApplication> getApplicationsByGroupId(Long groupId) {
        return applicationMapper.findByGroupId(groupId);
    }

    public List<TourApplication> getApplicationsByEmployeeId(Long employeeId) {
        return applicationMapper.findByEmployeeId(employeeId);
    }

    public List<TourApplication> getApplicationsByPaymentStatus(String paymentStatus) {
        return applicationMapper.findByPaymentStatus(paymentStatus);
    }

    @Transactional
    public Map<String, Object> createApplication(TourApplication application) {
        Map<String, Object> result = new HashMap<>();

        TourGroup tourGroup = tourGroupMapper.findById(application.getGroupId());
        if (tourGroup == null) {
            result.put("success", false);
            result.put("message", "旅游团不存在");
            return result;
        }

        Date today = new Date();
        if (today.after(tourGroup.getCutoffDate())) {
            result.put("success", false);
            result.put("message", "已过报名截止日期");
            return result;
        }

        int totalPeople = application.getAdultCount() + application.getChildCount();
        if (tourGroup.getEnrolledPeople() + totalPeople > tourGroup.getMaxPeople()) {
            result.put("success", false);
            result.put("message", "超过人数限额，当前剩余名额：" + (tourGroup.getMaxPeople() - tourGroup.getEnrolledPeople()));
            return result;
        }

        BigDecimal totalAmount = CalculationUtil.calculateTotalPrice(tourGroup.getPrice(), application.getAdultCount(), application.getChildCount());
        BigDecimal depositRate = CalculationUtil.calculateDepositRate(tourGroup.getDepartureDate());
        BigDecimal depositAmount = totalAmount.multiply(depositRate).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal balanceAmount = totalAmount.subtract(depositAmount).setScale(2, BigDecimal.ROUND_HALF_UP);

        application.setTotalAmount(totalAmount);
        application.setDepositAmount(depositAmount);
        application.setBalanceAmount(balanceAmount);
        application.setApplyDate(today);
        application.setPaymentStatus("未付订金");
        application.setApplicationStatus("正常");

        int rows = applicationMapper.insert(application);

        if (rows > 0) {
            tourGroupMapper.updateEnrolledPeople(application.getGroupId(), totalPeople);
            result.put("success", true);
            result.put("message", "申请创建成功");
            result.put("application", application);
            result.put("depositInfo", CalculationUtil.getDepositRateDescription(tourGroup.getDepartureDate()));
        } else {
            result.put("success", false);
            result.put("message", "申请创建失败");
        }

        return result;
    }

    @Transactional
    public Map<String, Object> updateApplication(TourApplication application) {
        Map<String, Object> result = new HashMap<>();

        TourApplication existing = applicationMapper.findById(application.getId());
        if (existing == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        if (!existing.getApplicationStatus().equals("正常")) {
            result.put("success", false);
            result.put("message", "该申请已被取消或变更，无法修改");
            return result;
        }

        int rows = applicationMapper.update(application);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "更新成功" : "更新失败");
        return result;
    }

    @Transactional
    public Map<String, Object> updatePaymentStatus(Long id, String paymentStatus) {
        Map<String, Object> result = new HashMap<>();

        TourApplication existing = applicationMapper.findById(id);
        if (existing == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        int rows = applicationMapper.updatePaymentStatus(id, paymentStatus);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "状态更新成功" : "状态更新失败");
        return result;
    }

    @Transactional
    public Map<String, Object> updateApplicationStatus(Long id, String applicationStatus) {
        Map<String, Object> result = new HashMap<>();

        TourApplication existing = applicationMapper.findById(id);
        if (existing == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        int rows = applicationMapper.updateApplicationStatus(id, applicationStatus);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "状态更新成功" : "状态更新失败");
        return result;
    }

    public Map<String, Object> calculateDepositInfo(Long groupId, int adultCount, int childCount) {
        Map<String, Object> result = new HashMap<>();

        TourGroup tourGroup = tourGroupMapper.findById(groupId);
        if (tourGroup == null) {
            result.put("success", false);
            result.put("message", "旅游团不存在");
            return result;
        }

        BigDecimal totalAmount = CalculationUtil.calculateTotalPrice(tourGroup.getPrice(), adultCount, childCount);
        BigDecimal depositRate = CalculationUtil.calculateDepositRate(tourGroup.getDepartureDate());
        BigDecimal depositAmount = totalAmount.multiply(depositRate).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal balanceAmount = totalAmount.subtract(depositAmount).setScale(2, BigDecimal.ROUND_HALF_UP);

        result.put("success", true);
        result.put("totalAmount", totalAmount);
        result.put("depositRate", depositRate.multiply(new BigDecimal("100")).toString() + "%");
        result.put("depositAmount", depositAmount);
        result.put("balanceAmount", balanceAmount);
        result.put("depositInfo", CalculationUtil.getDepositRateDescription(tourGroup.getDepartureDate()));
        return result;
    }
}
