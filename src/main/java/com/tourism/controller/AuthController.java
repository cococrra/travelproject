package com.tourism.controller;

import com.tourism.entity.Employee;
import com.tourism.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginData, HttpSession session) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        Map<String, Object> result = authService.login(username, password);

        if ((boolean) result.get("success")) {
            Employee employee = (Employee) result.get("employee");
            session.setAttribute("employeeId", employee.getId());
            session.setAttribute("employee", employee);
        }

        return result;
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        session.invalidate();
        result.put("success", true);
        result.put("message", "退出登录成功");
        return result;
    }

    @GetMapping("/current")
    public Map<String, Object> getCurrentUser(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        Employee employee = (Employee) session.getAttribute("employee");

        if (employee != null) {
            result.put("success", true);
            result.put("employee", employee);
        } else {
            result.put("success", false);
            result.put("message", "未登录");
        }

        return result;
    }
}
