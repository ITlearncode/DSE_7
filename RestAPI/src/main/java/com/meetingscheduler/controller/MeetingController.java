package com.meetingscheduler.controller;

import com.scheduler.api.MeetingsApi;
import com.scheduler.model.MeetingPoll;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// IMPORTANT: This static import is required for 'linkTo' and 'methodOn' to work
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
public class MeetingController implements MeetingsApi {

    // Using UUID as the key to match the ID type, preventing type mismatch errors
    private final Map<UUID, MeetingPoll> meetingPolls = new HashMap<>();

    /**
     * Implementing the getMeeting method.
     * Note: The parameter is UUID, not String, to match the generated MeetingsApi interface.
     */
    @Override
    public ResponseEntity<EntityModel<MeetingPoll>> getMeeting(UUID id) {
        // 1. Check if the meeting exists
        MeetingPoll poll = meetingPolls.get(id);
        if (poll == null) {
            return ResponseEntity.notFound().build();
        }

        // 2. Create the EntityModel (HATEOAS container)
        EntityModel<MeetingPoll> model = EntityModel.of(poll);

        // 3. Add HATEOAS Link: Self link (navigates to this specific resource)
        // 'methodOn' allows us to point to the controller method safely
        Link selfLink = linkTo(methodOn(MeetingController.class).getMeeting(id)).withSelfRel();
        model.add(selfLink);

        // 4. Return the response
        return ResponseEntity.ok(model);
    }

    /**
     * Example method to create/store a meeting. 
     * This handles the 'put' and 'setId' errors you saw.
     */
    @Override
    public ResponseEntity<EntityModel<MeetingPoll>> createMeeting(MeetingPoll meetingPoll) {
        // Ensure ID is set. If the object passed has no ID, generate one.
        if (meetingPoll.getId() == null) {
            meetingPoll.setId(UUID.randomUUID());
        }
        
        // Store in the map. 
        // FIX: The map key is UUID, so we pass meetingPoll.getId() directly (not as String)
        meetingPolls.put(meetingPoll.getId(), meetingPoll);

        // Create HATEOAS resource for the response
        EntityModel<MeetingPoll> model = EntityModel.of(meetingPoll);
        
        // Add link to the newly created resource
        Link selfLink = linkTo(methodOn(MeetingController.class).getMeeting(meetingPoll.getId())).withSelfRel();
        model.add(selfLink);

        return ResponseEntity.status(HttpStatus.CREATED).body(model);
    }
    
    // You can implement other methods (addSlot, etc.) here following the same pattern
}