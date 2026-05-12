package com.tourism.controller;

import com.tourism.entity.CancelRecord;
import com.tourism.service.CancelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cancels")
@CrossOrigin
public class CancelController {

    @Autowired
    private CancelService cancelService;

    @GetMapping
    public List<CancelRecord> getAllCancelRecords() {
        return cancelService.getAllCancelRecords();
    }

    @GetMapping("/application/{applicationId}")
    public List<CancelRecord> getCancelRecordsByApplicationId(@PathVariable Long applicationId) {
        return cancelService.getCancelRecordsByApplicationId(applicationId);
    }

    @GetMapping("/calculate")
    public Map<String, Object> calculateCancelFee(@RequestParam Long applicationId, @RequestParam int cancelCount) {
        return cancelService.calculateCancelFee(applicationId, cancelCount);
    }

    @PostMapping("/partial/{applicationId}")
    public Map<String, Object> partialCancel(
            @PathVariable Long applicationId,
            @RequestParam int cancelCount,
            @RequestParam BigDecimal serviceFee,
            @RequestParam BigDecimal refundAmount,
            @RequestParam Long operatorId,
            @RequestParam(required = false) String remark) {
        return cancelService.partialCancel(applicationId, cancelCount, serviceFee, refundAmount, operatorId, remark);
    }

    @PostMapping("/full/{applicationId}")
    public Map<String, Object> fullCancel(
            @PathVariable Long applicationId,
            @RequestParam Long operatorId,
            @RequestParam(required = false) String remark) {
        return cancelService.fullCancel(applicationId, operatorId, remark);
    }
}
