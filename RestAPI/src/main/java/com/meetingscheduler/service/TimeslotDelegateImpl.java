package com.meetingscheduler.service;


import com.scheduler.api.TimeslotsApiDelegate;
import com.scheduler.model.*;
import com.meetingscheduler.repository.MeetingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Implementation of TimeslotsApiDelegate.
 * This handles adding and removing time slots from meetings.
 */
@Service
public class TimeslotDelegateImpl implements TimeslotsApiDelegate {

    private final MeetingRepository repository;

    @Autowired
    public TimeslotDelegateImpl(MeetingRepository repository) {
        this.repository = repository;
    }

    @Override
    public ResponseEntity<TimeSlot> addTimeSlot(UUID meetingId, TimeSlotRequest request) {
        Optional<MeetingPoll> meetingOpt = repository.findById(meetingId);
        
        if (meetingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        MeetingPoll meeting = meetingOpt.get();
        
        // Create new timeslot
        TimeSlot timeslot = new TimeSlot();
        timeslot.setId(UUID.randomUUID());
        timeslot.setStartTime(request.getStartTime());
        timeslot.setEndTime(request.getEndTime());
        timeslot.setLinks(createTimeslotLinks(meetingId, timeslot.getId()));
        
        // Add to meeting's timeslots
        List<TimeSlot> timeslots = new ArrayList<>(meeting.getTimeslots());
        timeslots.add(timeslot);
        meeting.setTimeslots(timeslots);
        
        repository.save(meeting);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(timeslot);
    }

    @Override
    public ResponseEntity<Void> removeTimeSlot(UUID meetingId, UUID timeslotId) {
        Optional<MeetingPoll> meetingOpt = repository.findById(meetingId);
        
        if (meetingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        MeetingPoll meeting = meetingOpt.get();
        List<TimeSlot> originalSlots = meeting.getTimeslots();
        List<TimeSlot> newSlots = new ArrayList<>();
        
        // Filter out the timeslot to remove
        for (TimeSlot ts : originalSlots) {
            if (!ts.getId().equals(timeslotId)) {
                newSlots.add(ts);
            }
        }
        
        // Check if timeslot was found
        if (newSlots.size() == originalSlots.size()) {
            return ResponseEntity.notFound().build();
        }
        
        meeting.setTimeslots(newSlots);
        repository.save(meeting);
        
        return ResponseEntity.noContent().build();
    }

    private Map<String, Link> createTimeslotLinks(UUID meetingId, UUID timeslotId) {
        Map<String, Link> links = new HashMap<>();
        
        Link delete = new Link();
        delete.setHref("/api/v1/meetings/" + meetingId + "/timeslots/" + timeslotId);
        delete.setMethod("DELETE");
        links.put("delete", delete);
        
        return links;
    }
}
