package com.tourism.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

public class CalculationUtil {

    private static final int DAYS_60 = 60;
    private static final int DAYS_30 = 30;
    private static final int DAYS_10 = 10;

    private static final BigDecimal DEPOSIT_RATE_60_DAYS = new BigDecimal("0.10");
    private static final BigDecimal DEPOSIT_RATE_30_DAYS = new BigDecimal("0.20");
    private static final BigDecimal DEPOSIT_RATE_FULL = new BigDecimal("1.00");

    private static final BigDecimal CANCEL_RATE_30_DAYS = BigDecimal.ZERO;
    private static final BigDecimal CANCEL_RATE_10_DAYS = new BigDecimal("0.20");
    private static final BigDecimal CANCEL_RATE_1_DAY = new BigDecimal("0.50");
    private static final BigDecimal CANCEL_RATE_SAME_DAY = new BigDecimal("1.00");

    public static BigDecimal calculateDepositRate(Date departureDate) {
        long daysUntilDeparture = calculateDaysUntil(departureDate);

        if (daysUntilDeparture >= DAYS_60) {
            return DEPOSIT_RATE_60_DAYS;
        } else if (daysUntilDeparture >= DAYS_30) {
            return DEPOSIT_RATE_30_DAYS;
        } else {
            return DEPOSIT_RATE_FULL;
        }
    }

    public static BigDecimal calculateDepositAmount(BigDecimal unitPrice, int adultCount, int childCount, Date departureDate) {
        BigDecimal totalPrice = calculateTotalPrice(unitPrice, adultCount, childCount);
        BigDecimal rate = calculateDepositRate(departureDate);
        return totalPrice.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateTotalPrice(BigDecimal unitPrice, int adultCount, int childCount) {
        BigDecimal adultTotal = unitPrice.multiply(new BigDecimal(adultCount));
        BigDecimal childTotal = unitPrice.multiply(new BigDecimal(childCount)).multiply(new BigDecimal("0.50"));
        return adultTotal.add(childTotal).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateBalanceAmount(BigDecimal totalAmount, BigDecimal depositAmount) {
        return totalAmount.subtract(depositAmount).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateCancelRate(Date cancelDate, Date departureDate) {
        long daysUntilDeparture = calculateDaysUntil(departureDate);
        long daysSinceCancelRequest = calculateDaysBetween(cancelDate, new Date());

        if (daysSinceCancelRequest >= DAYS_30) {
            return CANCEL_RATE_30_DAYS;
        } else if (daysSinceCancelRequest >= DAYS_10) {
            return CANCEL_RATE_10_DAYS;
        } else if (daysSinceCancelRequest >= 1) {
            return CANCEL_RATE_1_DAY;
        } else {
            return CANCEL_RATE_SAME_DAY;
        }
    }

    public static BigDecimal calculateServiceFee(BigDecimal paidAmount, BigDecimal cancelRate) {
        return paidAmount.multiply(cancelRate).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateRefundAmount(BigDecimal paidAmount, BigDecimal serviceFee) {
        return paidAmount.subtract(serviceFee).setScale(2, RoundingMode.HALF_UP);
    }

    public static long calculateDaysUntil(Date departureDate) {
        if (departureDate == null) {
            return 0;
        }
        long diff = departureDate.getTime() - new Date().getTime();
        return diff / (1000 * 60 * 60 * 24);
    }

    public static long calculateDaysBetween(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        long diff = endDate.getTime() - startDate.getTime();
        return diff / (1000 * 60 * 60 * 24);
    }

    public static String getDepositRateDescription(Date departureDate) {
        long daysUntilDeparture = calculateDaysUntil(departureDate);

        if (daysUntilDeparture >= DAYS_60) {
            return "距出发" + daysUntilDeparture + "天，订金比例10%";
        } else if (daysUntilDeparture >= DAYS_30) {
            return "距出发" + daysUntilDeparture + "天，订金比例20%";
        } else {
            return "距出发" + daysUntilDeparture + "天，需支付全款";
        }
    }

    public static String getCancelRateDescription(Date cancelDate) {
        long daysSinceCancel = calculateDaysBetween(cancelDate, new Date());

        if (daysSinceCancel >= DAYS_30) {
            return "取消时间超过1个月，手续费0%";
        } else if (daysSinceCancel >= DAYS_10) {
            return "取消时间1个月到10天，手续费20%";
        } else if (daysSinceCancel >= 1) {
            return "取消时间10天到1天，手续费50%";
        } else {
            return "出发当天取消，手续费100%";
        }
    }
}
