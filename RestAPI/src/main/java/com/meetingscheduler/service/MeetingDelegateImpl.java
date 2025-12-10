package com.meetingscheduler.service;


import com.scheduler.api.MeetingsApiDelegate;
import com.scheduler.model.*;
import com.meetingscheduler.repository.MeetingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.*;

/**
 * Implementation of MeetingsApiDelegate.
 * This is where you write your business logic for meeting operations.
 */
@Service
public class MeetingDelegateImpl implements MeetingsApiDelegate {

    private final MeetingRepository repository;

    @Autowired
    public MeetingDelegateImpl(MeetingRepository repository) {
        this.repository = repository;
    }

    @Override
    public ResponseEntity<GetAllMeetings200Response> getAllMeetings() {
        List<MeetingPoll> meetings = repository.findAll();
        
        // Add HATEOAS links to each meeting
        for (MeetingPoll meeting : meetings) {
            meeting.setLinks(createMeetingLinks(meeting.getId()));
        }
        
        // Create response with meetings and links
        GetAllMeetings200Response response = new GetAllMeetings200Response();
        response.setMeetings(meetings);
        response.setLinks(createRootLinks());
        
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<MeetingPoll> createMeeting(CreateMeetingRequest request) {
        MeetingPoll meeting = new MeetingPoll();
        meeting.setId(UUID.randomUUID());
        meeting.setTitle(request.getTitle());
        meeting.setDescription(request.getDescription());
        meeting.setCreatorName(request.getCreatorName());
        meeting.setCreatedAt(OffsetDateTime.now());
        
        // Create timeslots from request
        List<TimeSlot> timeslots = new ArrayList<>();
        for (TimeSlotRequest tsReq : request.getTimeslots()) {
            TimeSlot ts = new TimeSlot();
            ts.setId(UUID.randomUUID());
            ts.setStartTime(tsReq.getStartTime());
            ts.setEndTime(tsReq.getEndTime());
            ts.setLinks(createTimeslotLinks(meeting.getId(), ts.getId()));
            timeslots.add(ts);
        }
        meeting.setTimeslots(timeslots);
        meeting.setLinks(createMeetingLinks(meeting.getId()));
        
        repository.save(meeting);
        return ResponseEntity.status(HttpStatus.CREATED).body(meeting);
    }

    @Override
    public ResponseEntity<MeetingPoll> getMeetingById(UUID meetingId) {
        Optional<MeetingPoll> meeting = repository.findById(meetingId);
        
        if (meeting.isPresent()) {
            MeetingPoll m = meeting.get();
            m.setLinks(createMeetingLinks(m.getId()));
            return ResponseEntity.ok(m);
        }
        
        return ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<Void> deleteMeeting(UUID meetingId) {
        boolean deleted = repository.deleteById(meetingId);
        return deleted ? 
            ResponseEntity.noContent().build() : 
            ResponseEntity.notFound().build();
    }

    // Helper methods for HATEOAS links
    
    private Map<String, Link> createRootLinks() {
        Map<String, Link> links = new HashMap<>();
        Link self = new Link();
        self.setHref("/api/v1/meetings");
        self.setMethod("GET");
        links.put("self", self);
        return links;
    }

    private Map<String, Link> createMeetingLinks(UUID meetingId) {
        Map<String, Link> links = new HashMap<>();
        
        Link self = new Link();
        self.setHref("/api/v1/meetings/" + meetingId);
        self.setMethod("GET");
        links.put("self", self);
        
        Link delete = new Link();
        delete.setHref("/api/v1/meetings/" + meetingId);
        delete.setMethod("DELETE");
        links.put("delete", delete);
        
        return links;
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