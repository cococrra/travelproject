package com.tourism.service;

import com.tourism.entity.TourGroup;
import com.tourism.mapper.TourGroupMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TourGroupService {

    @Autowired
    private TourGroupMapper tourGroupMapper;

    public List<TourGroup> getAllTourGroups() {
        return tourGroupMapper.findAll();
    }

    public TourGroup getTourGroupById(Long id) {
        return tourGroupMapper.findById(id);
    }

    public TourGroup getTourGroupByCode(String groupCode) {
        return tourGroupMapper.findByGroupCode(groupCode);
    }

    public List<TourGroup> getTourGroupsByStatus(String status) {
        return tourGroupMapper.findByStatus(status);
    }

    public List<TourGroup> getAvailableGroups() {
        return tourGroupMapper.findAvailableGroups();
    }

    public Map<String, Object> createTourGroup(TourGroup tourGroup) {
        Map<String, Object> result = new HashMap<>();

        if (tourGroupMapper.findByGroupCode(tourGroup.getGroupCode()) != null) {
            result.put("success", false);
            result.put("message", "团代码已存在");
            return result;
        }

        if (tourGroup.getDepartureDate().before(new Date())) {
            result.put("success", false);
            result.put("message", "出发日期不能早于当前日期");
            return result;
        }

        if (tourGroup.getCutoffDate().after(tourGroup.getDepartureDate())) {
            result.put("success", false);
            result.put("message", "截止日期不能晚于出发日期");
            return result;
        }

        tourGroup.setEnrolledPeople(0);
        tourGroup.setStatus("招募中");

        int rows = tourGroupMapper.insert(tourGroup);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "创建成功" : "创建失败");
        result.put("tourGroup", tourGroup);
        return result;
    }

    public Map<String, Object> updateTourGroup(TourGroup tourGroup) {
        Map<String, Object> result = new HashMap<>();

        TourGroup existing = tourGroupMapper.findById(tourGroup.getId());
        if (existing == null) {
            result.put("success", false);
            result.put("message", "旅游团不存在");
            return result;
        }

        if (existing.getStatus().equals("已结束") || existing.getStatus().equals("已出发")) {
            result.put("success", false);
            result.put("message", "已出发或已结束的团不能修改");
            return result;
        }

        int rows = tourGroupMapper.update(tourGroup);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "更新成功" : "更新失败");
        return result;
    }

    public Map<String, Object> updateTourGroupStatus(Long id, String status) {
        Map<String, Object> result = new HashMap<>();

        TourGroup existing = tourGroupMapper.findById(id);
        if (existing == null) {
            result.put("success", false);
            result.put("message", "旅游团不存在");
            return result;
        }

        existing.setStatus(status);
        int rows = tourGroupMapper.update(existing);

        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "状态更新成功" : "状态更新失败");
        return result;
    }

    public Map<String, Object> deleteTourGroup(Long id) {
        Map<String, Object> result = new HashMap<>();

        TourGroup existing = tourGroupMapper.findById(id);
        if (existing == null) {
            result.put("success", false);
            result.put("message", "旅游团不存在");
            return result;
        }

        if (existing.getEnrolledPeople() > 0) {
            result.put("success", false);
            result.put("message", "已有报名人数，不能删除");
            return result;
        }

        int rows = tourGroupMapper.deleteById(id);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "删除成功" : "删除失败");
        return result;
    }

    public Map<String, Object> checkApplicationCondition(Long groupId, int applyCount) {
        Map<String, Object> result = new HashMap<>();

        TourGroup tourGroup = tourGroupMapper.findById(groupId);
        if (tourGroup == null) {
            result.put("success", false);
            result.put("message", "旅游团不存在");
            return result;
        }

        Date today = new Date();
        if (today.after(tourGroup.getCutoffDate())) {
            result.put("success", false);
            result.put("message", "已过报名截止日期");
            return result;
        }

        if (tourGroup.getEnrolledPeople() + applyCount > tourGroup.getMaxPeople()) {
            result.put("success", false);
            result.put("message", "超过人数限额，当前剩余名额：" + (tourGroup.getMaxPeople() - tourGroup.getEnrolledPeople()));
            return result;
        }

        if (!tourGroup.getStatus().equals("招募中")) {
            result.put("success", false);
            result.put("message", "该团不在招募中状态");
            return result;
        }

        result.put("success", true);
        result.put("message", "可以申请报名");
        result.put("tourGroup", tourGroup);
        return result;
    }
}
