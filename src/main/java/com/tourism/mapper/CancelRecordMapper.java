package com.tourism.mapper;

import com.tourism.entity.CancelRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CancelRecordMapper {
    List<CancelRecord> findAll();

    List<CancelRecord> findByApplicationId(@Param("applicationId") Long applicationId);

    CancelRecord findById(@Param("id") Long id);

    int insert(CancelRecord cancelRecord);

    int update(CancelRecord cancelRecord);

    int deleteById(@Param("id") Long id);
}
