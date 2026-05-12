package com.tourism.mapper;

import com.tourism.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

@Mapper
public interface PaymentRecordMapper {
    List<PaymentRecord> findAll();

    List<PaymentRecord> findByApplicationId(@Param("applicationId") Long applicationId);

    List<PaymentRecord> findByPaymentDate(@Param("paymentDate") Date paymentDate);

    List<PaymentRecord> findByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    PaymentRecord findById(@Param("id") Long id);

    int insert(PaymentRecord paymentRecord);

    int update(PaymentRecord paymentRecord);

    int deleteById(@Param("id") Long id);
}
