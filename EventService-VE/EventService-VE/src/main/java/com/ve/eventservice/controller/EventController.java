package com.ve.eventservice.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ve.eventservice.dto.EventDTO;
import com.ve.eventservice.service.EventService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/events")
public class EventController {

	@Autowired
    private  EventService eventService;
	
	@GetMapping("/public")
	public ResponseEntity<String>publicAccess(){
		return ResponseEntity.ok("This is public event");
	}
	
    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER')")
    @PostMapping("/createEvent")
    public ResponseEntity<EventDTO> createEvent(@RequestBody EventDTO eventDTO) {
        EventDTO createdEvent = eventService.createEvent(eventDTO);
        return new ResponseEntity<>(createdEvent,HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER','ATTENDEE')")
    @GetMapping("/{id}")
    public ResponseEntity<EventDTO> getEventById(@PathVariable Long id) {
        EventDTO event = eventService.getEventById(id);
        return new ResponseEntity<>(event,HttpStatus.OK);
//    	  throw new RuntimeException("StimulatedException");
    }

    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER','ATTENDEE')")
    @GetMapping("/allEvents")
    public ResponseEntity<List<EventDTO>> getAllEvents() {
        List<EventDTO> events = eventService.getAllEvents();
        return new ResponseEntity<>(events,HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER','ATTENDEE')")
    @GetMapping("/organizer/{organizerId}")
    public ResponseEntity<List<EventDTO>> getEventsByOrganizer(@PathVariable Long organizerId) {
        List<EventDTO> events = eventService.getEventsByOrganizer(organizerId);
        return new ResponseEntity<>(events,HttpStatus.OK);
    }
}
