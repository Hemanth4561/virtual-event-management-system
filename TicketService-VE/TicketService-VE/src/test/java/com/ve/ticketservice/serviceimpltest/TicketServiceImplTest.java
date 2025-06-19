package com.ve.ticketservice.serviceimpltest;


import com.ve.eventservice.dto.EventDTO;
import com.ve.ticketservice.dto.TicketDTO;
import com.ve.ticketservice.entity.Ticket;
import com.ve.ticketservice.exception.BadRequestException;
import com.ve.ticketservice.exception.TicketNotFoundException;
import com.ve.ticketservice.feignclient.EventClient;
import com.ve.ticketservice.feignclient.UserClient;
import com.ve.ticketservice.repository.TicketRepository;
import com.ve.ticketservice.service.TicketServiceImpl;
import com.ve.userservice.dto.UserDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TicketServiceImplTest {

    @InjectMocks
    private TicketServiceImpl ticketService;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserClient userClient;

    @Mock
    private EventClient eventClient;

    private Ticket ticket;
    private TicketDTO ticketDTO;
    private UserDTO userDTO;
    private EventDTO eventDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        ticket = Ticket.builder()
                .id(1L)
                .eventId(100L)
                .eventName("Tech Talk")
                .userId(200L)
                .username("hemanth")
                .bookingTime(LocalDateTime.now())
                .build();

        userDTO = UserDTO.builder()
                .id(200L)
                .username("hemanth")
                .build();

        eventDTO = EventDTO.builder()
                .id(100L)
                .title("Tech Talk")
                .build();
    }

    @Test
    void testBookTicket_Success() {
        when(userClient.getUserById(200L)).thenReturn(userDTO);
        when(eventClient.getEventById(100L)).thenReturn(eventDTO);
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);

        TicketDTO result = ticketService.bookTicket(100L, 200L);
        assertEquals("Tech Talk", result.getEventName());
        assertEquals("hemanth", result.getUsername());
    }

    @Test
    void testGetTicketsByUser_Success() {
        when(ticketRepository.findByUserId(200L)).thenReturn(List.of(ticket));
        List<TicketDTO> result = ticketService.getTicketsByUser(200L);
        assertEquals(1, result.size());
    }

    @Test
    void testGetTicketsByUser_NullUserId() {
        assertThrows(BadRequestException.class, () -> ticketService.getTicketsByUser(null));
    }

    @Test
    void testGetTicketById_Success() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        TicketDTO result = ticketService.getTicketById(1L);
        assertEquals("Tech Talk", result.getEventName());
    }


    @Test
    void testGetTicketById_NullId() {
        assertThrows(BadRequestException.class, () -> ticketService.getTicketById(null));
    }

    @Test
    void testGetTicketById_NotFound() {
        when(ticketRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(TicketNotFoundException.class, () -> ticketService.getTicketById(99L));
    }

    @Test
    void testGetTicketsByEvent_Success() {
        when(ticketRepository.findByEventId(100L)).thenReturn(List.of(ticket));
        List<TicketDTO> result = ticketService.getTicketsByEvent(100L);
        assertEquals(1, result.size());
    }

    @Test
    void testGetTicketsByEvent_NullEventId() {
        assertThrows(BadRequestException.class, () -> ticketService.getTicketsByEvent(null));
    }

    @Test
    void testGetTicketsByEvent_EmptyList() {
        when(ticketRepository.findByEventId(100L)).thenReturn(Collections.emptyList());
        assertThrows(RuntimeException.class, () -> ticketService.getTicketsByEvent(100L));
    }

    @Test
    void testGetAllTickets_Success() {
        when(ticketRepository.findAll()).thenReturn(List.of(ticket));
        List<TicketDTO> result = ticketService.getAllTickets();
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllTickets_EmptyList() {
        when(ticketRepository.findAll()).thenReturn(Collections.emptyList());
        assertThrows(RuntimeException.class, () -> ticketService.getAllTickets());
    }
}

