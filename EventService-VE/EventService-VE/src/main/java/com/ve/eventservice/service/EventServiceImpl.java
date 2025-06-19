package com.ve.eventservice.service;



import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ve.eventservice.dto.EventDTO;
import com.ve.eventservice.entity.Event;
import com.ve.eventservice.exception.EventNotFoundException;
import com.ve.eventservice.repository.EventRepository;

import lombok.RequiredArgsConstructor;

@Service
public class EventServiceImpl implements EventService {

	Logger log=LoggerFactory.getLogger(EventServiceImpl.class);
	
	@Autowired
    private  EventRepository eventRepository;


	@Override
	public EventDTO createEvent(EventDTO eventDTO) {
		log.info("Event is created with : {}",eventDTO.getId());
	    Event event = Event.builder()
	            .title(eventDTO.getTitle())
	            .description(eventDTO.getDescription())
	            .startTime(eventDTO.getStartTime())
	            .endTime(eventDTO.getEndTime())
	            .location(eventDTO.getLocation())
	            .capacity(eventDTO.getCapacity())
	            .organizerId(eventDTO.getOrganizerId())
	            .build();

	    Event savedEvent = eventRepository.save(event);
	    return mapToDTO(savedEvent);
	}

	@Override
	public EventDTO getEventById(Long id) {
		log.info("Fetching the event by id: {}",id);
		Event event = eventRepository.findById(id)
				.orElseThrow(() -> new EventNotFoundException("Event not found"));
		return mapToDTO(event);
		
	}
	@Override
	public List<EventDTO> getAllEvents() {
		log.info("Fetching the all the events: {}");
		List<EventDTO> eventList = eventRepository.findAll().stream()
				.map(this::mapToDTO)
				.collect(Collectors.toList());
		if(eventList.isEmpty()) {
			throw new RuntimeException("No events are found");
		}
		return eventList;
	}


	@Override
	public List<EventDTO> getEventsByOrganizer(Long organizerId) {
		log.info("Fetching the all the events by organizer: {}",organizerId);
       List<EventDTO> eventList = eventRepository.findByOrganizerId(organizerId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
       if(eventList.isEmpty()) {
    	   throw new RuntimeException("No events are organized by the organizer");
       }
       return eventList;
		
	}

    private EventDTO mapToDTO(Event event) {
        return EventDTO.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .startTime(event.getStartTime())
                .endTime(event.getEndTime())
                .location(event.getLocation())
                .capacity(event.getCapacity())
                .organizerId(event.getOrganizerId())
                .build();
    }
    


}

