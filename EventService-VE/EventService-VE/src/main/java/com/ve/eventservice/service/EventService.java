package com.ve.eventservice.service;

import java.util.List;

import com.ve.eventservice.dto.EventDTO;

public interface EventService {
	public EventDTO createEvent(EventDTO eventDTO);
	 public EventDTO getEventById(Long id);
	 public List<EventDTO> getAllEvents() ;
	 public List<EventDTO> getEventsByOrganizer(Long organizerId);
}
