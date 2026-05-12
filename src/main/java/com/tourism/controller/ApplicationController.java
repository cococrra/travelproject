package com.tourism.controller;

import com.tourism.entity.TourApplication;
import com.tourism.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @GetMapping
    public List<TourApplication> getAllApplications() {
        return applicationService.getAllApplications();
    }

    @GetMapping("/{id}")
    public TourApplication getApplicationById(@PathVariable Long id) {
        return applicationService.getApplicationById(id);
    }

    @GetMapping("/group/{groupId}")
    public List<TourApplication> getApplicationsByGroupId(@PathVariable Long groupId) {
        return applicationService.getApplicationsByGroupId(groupId);
    }

    @GetMapping("/employee/{employeeId}")
    public List<TourApplication> getApplicationsByEmployeeId(@PathVariable Long employeeId) {
        return applicationService.getApplicationsByEmployeeId(employeeId);
    }

    @GetMapping("/payment-status/{paymentStatus}")
    public List<TourApplication> getApplicationsByPaymentStatus(@PathVariable String paymentStatus) {
        return applicationService.getApplicationsByPaymentStatus(paymentStatus);
    }

    @PostMapping
    public Map<String, Object> createApplication(@RequestBody TourApplication application) {
        return applicationService.createApplication(application);
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateApplication(@PathVariable Long id, @RequestBody TourApplication application) {
        application.setId(id);
        return applicationService.updateApplication(application);
    }

    @PutMapping("/{id}/payment-status")
    public Map<String, Object> updatePaymentStatus(@PathVariable Long id, @RequestParam String paymentStatus) {
        return applicationService.updatePaymentStatus(id, paymentStatus);
    }

    @PutMapping("/{id}/application-status")
    public Map<String, Object> updateApplicationStatus(@PathVariable Long id, @RequestParam String applicationStatus) {
        return applicationService.updateApplicationStatus(id, applicationStatus);
    }

    @GetMapping("/calculate-deposit")
    public Map<String, Object> calculateDepositInfo(@RequestParam Long groupId, @RequestParam int adultCount, @RequestParam int childCount) {
        return applicationService.calculateDepositInfo(groupId, adultCount, childCount);
    }
}
