package com.tourism.mapper;

import com.tourism.entity.Participant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ParticipantMapper {
    List<Participant> findByApplicationId(@Param("applicationId") Long applicationId);

    Participant findById(@Param("id") Long id);

    int insert(Participant participant);

    int insertBatch(@Param("participants") List<Participant> participants);

    int update(Participant participant);

    int deleteById(@Param("id") Long id);

    int deleteByApplicationId(@Param("applicationId") Long applicationId);

    int countByApplicationId(@Param("applicationId") Long applicationId);
}
