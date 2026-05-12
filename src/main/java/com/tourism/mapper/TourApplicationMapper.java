package com.tourism.mapper;

import com.tourism.entity.TourApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TourApplicationMapper {
    List<TourApplication> findAll();

    TourApplication findById(@Param("id") Long id);

    List<TourApplication> findByGroupId(@Param("groupId") Long groupId);

    List<TourApplication> findByEmployeeId(@Param("employeeId") Long employeeId);

    List<TourApplication> findByPaymentStatus(@Param("paymentStatus") String paymentStatus);

    List<TourApplication> findByApplicationStatus(@Param("applicationStatus") String applicationStatus);

    int insert(TourApplication application);

    int update(TourApplication application);

    int updatePaymentStatus(@Param("id") Long id, @Param("paymentStatus") String paymentStatus);

    int updateApplicationStatus(@Param("id") Long id, @Param("applicationStatus") String applicationStatus);

    int deleteById(@Param("id") Long id);
}
