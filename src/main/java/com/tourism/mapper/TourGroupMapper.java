package com.tourism.mapper;

import com.tourism.entity.TourGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

@Mapper
public interface TourGroupMapper {
    List<TourGroup> findAll();

    TourGroup findById(@Param("id") Long id);

    TourGroup findByGroupCode(@Param("groupCode") String groupCode);

    List<TourGroup> findByStatus(@Param("status") String status);

    List<TourGroup> findAvailableGroups();

    int insert(TourGroup tourGroup);

    int update(TourGroup tourGroup);

    int updateEnrolledPeople(@Param("id") Long id, @Param("count") Integer count);

    int deleteById(@Param("id") Long id);
}
