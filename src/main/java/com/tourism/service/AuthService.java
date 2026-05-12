package com.tourism.service;

import com.tourism.entity.Employee;
import com.tourism.mapper.EmployeeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private EmployeeMapper employeeMapper;

    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();

        Employee employee = employeeMapper.findByUsername(username);
        if (employee == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        if (!employee.getPassword().equals(password)) {
            result.put("success", false);
            result.put("message", "密码错误");
            return result;
        }

        result.put("success", true);
        result.put("message", "登录成功");
        result.put("employee", employee);
        return result;
    }

    public Employee getCurrentEmployee(Long id) {
        return employeeMapper.findById(id);
    }
}
