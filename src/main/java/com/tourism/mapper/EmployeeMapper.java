package com.tourism.mapper;

import com.tourism.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EmployeeMapper {
    Employee findByUsername(@Param("username") String username);

    Employee findById(@Param("id") Long id);

    int insert(Employee employee);

    int update(Employee employee);
}
