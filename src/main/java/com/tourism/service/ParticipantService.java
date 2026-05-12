package com.tourism.service;

import com.tourism.entity.Participant;
import com.tourism.mapper.ParticipantMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ParticipantService {

    @Autowired
    private ParticipantMapper participantMapper;

    public List<Participant> getParticipantsByApplicationId(Long applicationId) {
        return participantMapper.findByApplicationId(applicationId);
    }

    public Participant getParticipantById(Long id) {
        return participantMapper.findById(id);
    }

    public Map<String, Object> addParticipant(Participant participant) {
        Map<String, Object> result = new HashMap<>();

        int rows = participantMapper.insert(participant);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "添加成功" : "添加失败");
        result.put("participant", participant);
        return result;
    }

    @Transactional
    public Map<String, Object> addParticipants(List<Participant> participants) {
        Map<String, Object> result = new HashMap<>();

        if (participants == null || participants.isEmpty()) {
            result.put("success", false);
            result.put("message", "参加者列表为空");
            return result;
        }

        int rows = participantMapper.insertBatch(participants);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "批量添加成功" : "批量添加失败");
        result.put("count", rows);
        return result;
    }

    public Map<String, Object> updateParticipant(Participant participant) {
        Map<String, Object> result = new HashMap<>();

        Participant existing = participantMapper.findById(participant.getId());
        if (existing == null) {
            result.put("success", false);
            result.put("message", "参加者不存在");
            return result;
        }

        int rows = participantMapper.update(participant);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "更新成功" : "更新失败");
        return result;
    }

    public Map<String, Object> deleteParticipant(Long id) {
        Map<String, Object> result = new HashMap<>();

        Participant existing = participantMapper.findById(id);
        if (existing == null) {
            result.put("success", false);
            result.put("message", "参加者不存在");
            return result;
        }

        int rows = participantMapper.deleteById(id);
        result.put("success", rows > 0);
        result.put("message", rows > 0 ? "删除成功" : "删除失败");
        return result;
    }

    public int getParticipantCount(Long applicationId) {
        return participantMapper.countByApplicationId(applicationId);
    }
}
