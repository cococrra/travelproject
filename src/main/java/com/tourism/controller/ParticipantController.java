package com.tourism.controller;

import com.tourism.entity.Participant;
import com.tourism.service.ParticipantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/participants")
@CrossOrigin
public class ParticipantController {

    @Autowired
    private ParticipantService participantService;

    @GetMapping("/application/{applicationId}")
    public List<Participant> getParticipantsByApplicationId(@PathVariable Long applicationId) {
        return participantService.getParticipantsByApplicationId(applicationId);
    }

    @GetMapping("/{id}")
    public Participant getParticipantById(@PathVariable Long id) {
        return participantService.getParticipantById(id);
    }

    @PostMapping("/application/{applicationId}")
    public Map<String, Object> addParticipant(@PathVariable Long applicationId, @RequestBody Participant participant) {
        participant.setApplicationId(applicationId);
        return participantService.addParticipant(participant);
    }

    @PostMapping("/application/{applicationId}/batch")
    public Map<String, Object> addParticipants(@PathVariable Long applicationId, @RequestBody List<Participant> participants) {
        for (Participant p : participants) {
            p.setApplicationId(applicationId);
        }
        return participantService.addParticipants(participants);
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateParticipant(@PathVariable Long id, @RequestBody Participant participant) {
        participant.setId(id);
        return participantService.updateParticipant(participant);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteParticipant(@PathVariable Long id) {
        return participantService.deleteParticipant(id);
    }
}
