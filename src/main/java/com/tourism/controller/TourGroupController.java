package com.tourism.controller;

import com.tourism.entity.TourGroup;
import com.tourism.service.TourGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tour-groups")
@CrossOrigin
public class TourGroupController {

    @Autowired
    private TourGroupService tourGroupService;

    @GetMapping
    public List<TourGroup> getAllTourGroups() {
        return tourGroupService.getAllTourGroups();
    }

    @GetMapping("/{id}")
    public TourGroup getTourGroupById(@PathVariable Long id) {
        return tourGroupService.getTourGroupById(id);
    }

    @GetMapping("/status/{status}")
    public List<TourGroup> getTourGroupsByStatus(@PathVariable String status) {
        return tourGroupService.getTourGroupsByStatus(status);
    }

    @GetMapping("/available")
    public List<TourGroup> getAvailableGroups() {
        return tourGroupService.getAvailableGroups();
    }

    @GetMapping("/code/{groupCode}")
    public TourGroup getTourGroupByCode(@PathVariable String groupCode) {
        return tourGroupService.getTourGroupByCode(groupCode);
    }

    @PostMapping
    public Map<String, Object> createTourGroup(@RequestBody TourGroup tourGroup) {
        return tourGroupService.createTourGroup(tourGroup);
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateTourGroup(@PathVariable Long id, @RequestBody TourGroup tourGroup) {
        tourGroup.setId(id);
        return tourGroupService.updateTourGroup(tourGroup);
    }

    @PutMapping("/{id}/status")
    public Map<String, Object> updateTourGroupStatus(@PathVariable Long id, @RequestParam String status) {
        return tourGroupService.updateTourGroupStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteTourGroup(@PathVariable Long id) {
        return tourGroupService.deleteTourGroup(id);
    }

    @GetMapping("/{id}/check-apply")
    public Map<String, Object> checkApplicationCondition(@PathVariable Long id, @RequestParam int count) {
        return tourGroupService.checkApplicationCondition(id, count);
    }
}
