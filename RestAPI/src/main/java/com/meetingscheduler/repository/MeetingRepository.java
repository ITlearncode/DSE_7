package com.meetingscheduler.repository;

import com.scheduler.model.MeetingPoll;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory storage for meetings.
 * In production, you would use JPA/Hibernate with a real database.
 * For learning purposes, this Map works fine.
 */
@Repository
public class MeetingRepository {

    // This is our "database" - just a HashMap
    private final Map<UUID, MeetingPoll> meetings = new ConcurrentHashMap<>();

    public List<MeetingPoll> findAll() {
        return new ArrayList<>(meetings.values());
    }

    public Optional<MeetingPoll> findById(UUID id) {
        return Optional.ofNullable(meetings.get(id));
    }

    public MeetingPoll save(MeetingPoll meeting) {
        meetings.put(meeting.getId(), meeting);
        return meeting;
    }

    public boolean deleteById(UUID id) {
        return meetings.remove(id) != null;
    }
}
