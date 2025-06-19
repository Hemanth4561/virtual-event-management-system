package com.ve.eventservice.servicepimpl;


import com.ve.eventservice.dto.EventDTO;
import com.ve.eventservice.entity.Event;
import com.ve.eventservice.exception.EventNotFoundException;
import com.ve.eventservice.repository.EventRepository;
import com.ve.eventservice.service.EventServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class EventServiceImplTest {

    @InjectMocks
    private EventServiceImpl eventService;

    @Mock
    private EventRepository eventRepository;

    private Event event;
    private EventDTO eventDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        event = Event.builder()
                .id(1L)
                .title("Tech Conference")
                .description("Annual tech event")
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(2))
                .location("Bangalore")
                .capacity(100)
                .organizerId(10L)
                .build();

        eventDTO = EventDTO.builder()
                .id(1L)
                .title("Tech Conference")
                .description("Annual tech event")
                .startTime(event.getStartTime())
                .endTime(event.getEndTime())
                .location("Bangalore")
                .capacity(100)
                .organizerId(10L)
                .build();
    }

    @Test
    void testCreateEvent_Success() {
        when(eventRepository.save(any(Event.class))).thenReturn(event);
        EventDTO result = eventService.createEvent(eventDTO);
        assertEquals("Tech Conference", result.getTitle());
    }

    @Test
    void testCreateEvent_NullFields() {
        EventDTO invalidDTO = EventDTO.builder().build();
        when(eventRepository.save(any(Event.class))).thenReturn(new Event());

        EventDTO result = eventService.createEvent(invalidDTO);
        assertNull(result.getTitle());
        assertNull(result.getStartTime());
    }

    @Test
    void testGetEventById_Success() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        EventDTO result = eventService.getEventById(1L);
        assertEquals("Tech Conference", result.getTitle());
    }

    @Test
    void testGetEventById_NotFound() {
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EventNotFoundException.class, () -> eventService.getEventById(1L));
    }

    @Test
    void testGetAllEvents_Success() {
        when(eventRepository.findAll()).thenReturn(List.of(event));
        List<EventDTO> result = eventService.getAllEvents();
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllEvents_EmptyList() {
        when(eventRepository.findAll()).thenReturn(Collections.emptyList());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> eventService.getAllEvents());
        assertEquals("No events are found", exception.getMessage());
    }

    @Test
    void testGetEventsByOrganizer_Success() {
        when(eventRepository.findByOrganizerId(10L)).thenReturn(List.of(event));
        List<EventDTO> result = eventService.getEventsByOrganizer(10L);
        assertEquals(1, result.size());
    }

    @Test
    void testGetEventsByOrganizer_EmptyList() {
        when(eventRepository.findByOrganizerId(10L)).thenReturn(Collections.emptyList());
        RuntimeException exception = assertThrows(RuntimeException.class, () -> eventService.getEventsByOrganizer(10L));
        assertEquals("No events are organized by the organizer", exception.getMessage());
    }

    @Test
    void testGetEventsByOrganizer_NullOrganizerId() {
        when(eventRepository.findByOrganizerId(null)).thenReturn(Collections.emptyList());
        assertThrows(RuntimeException.class, () -> eventService.getEventsByOrganizer(null));
    }

    @Test
    void testCreateEvent_NegativeCapacity() {
        EventDTO invalidDTO = EventDTO.builder()
                .title("Invalid Event")
                .capacity(-10)
                .build();

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
            Event saved = invocation.getArgument(0);
            assertTrue(saved.getCapacity() < 0);
            return saved;
        });

        EventDTO result = eventService.createEvent(invalidDTO);
        assertEquals(-10, result.getCapacity());
    }
}

