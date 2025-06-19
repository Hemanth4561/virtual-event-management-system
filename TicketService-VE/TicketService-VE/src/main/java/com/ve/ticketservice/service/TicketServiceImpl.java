package com.ve.ticketservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ve.eventservice.dto.EventDTO;
import com.ve.ticketservice.dto.TicketDTO;
import com.ve.ticketservice.entity.Ticket;
import com.ve.ticketservice.exception.BadRequestException;
import com.ve.ticketservice.exception.TicketNotFoundException;
import com.ve.ticketservice.feignclient.EventClient;
import com.ve.ticketservice.feignclient.UserClient;
import com.ve.ticketservice.repository.TicketRepository;
import com.ve.userservice.dto.UserDTO;
import com.ve.userservice.entity.Role;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {
	
	Logger log=LoggerFactory.getLogger(TicketServiceImpl.class);

    private final TicketRepository ticketRepository;
    private final UserClient userClient;
    private final EventClient eventClient;
    
    
    public TicketDTO bookTicket(Long eventId, Long userId) {
        log.info("Booking the for : eventId {} ,userId {}", eventId, userId);

        // These two are now resilient individual calls
        UserDTO user = getUserWithCircuitBreaker(userId);
        EventDTO event = getEventWithCircuitBreaker(eventId);
        if ("Fallback Event".equals(event.getTitle())) {
            throw new RuntimeException("Cannot book ticket: Event service is unavailable.");
        }
        if ("Fallback User".equals(user.getUsername())) {
            throw new RuntimeException("Cannot book ticket: User service is unavailable.");
        }

        Ticket ticket = Ticket.builder()
                .eventId(eventId)
                .eventName(event.getTitle())
                .userId(userId)
                .username(user.getUsername())
                .bookingTime(LocalDateTime.now())
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);
        return mapToDTO(savedTicket);
    }

    @CircuitBreaker(name = "USERSERVICE", fallbackMethod = "userFallback")
    public UserDTO getUserWithCircuitBreaker(Long userId) {
//        return userClient.getUserById(userId);
        try {
        	return userClient.getUserById(userId);
        } catch (Exception e) {
        	return userFallback(userId, e);
        }
    }

    @CircuitBreaker(name = "EVENTSERVICE-VE", fallbackMethod = "eventFallback")
    public EventDTO getEventWithCircuitBreaker(Long eventId) {
//        return eventClient.getEventById(eventId);
    	    try {
    	        return eventClient.getEventById(eventId);
    	    } catch (Exception e) {
    	        return eventFallback(eventId, e);
    	    }

    }

    // --- Fallback Methods ---
    public UserDTO userFallback(Long userId, Throwable t) {
        log.warn("User fallback triggered for userId: {}. Reason: {}", userId, t.toString());
        return UserDTO.builder()
                .id(userId)
                .username("Fallback User")
                .email("unavailable@example.com")
                .password("N/A")
                .role(Role.ATTENDEE)
                .build();
    }

    public EventDTO eventFallback(Long eventId, Throwable t) {
        log.warn("Event fallback triggered for eventId: {}. Reason: {}", eventId, t.toString());
        return EventDTO.builder()
                .id(eventId)
                .title("Fallback Event")
                .description("Event service unavailable")
                .location("Unknown")
                .capacity(0)
                .organizerId(null)
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(2))
                .build();
    }


    @Override
    public List<TicketDTO> getTicketsByUser(Long userId) {
    	log.info("Fetching tickets by userID: {}", userId);
    	if(userId == null) {
    		throw new BadRequestException("User Id is Invalid or can not be null");
    	}
        return ticketRepository.findByUserId(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TicketDTO getTicketById(Long ticketId) {
    	log.info("Fetching Tickets by ticket ID: {}", ticketId);
    	if(ticketId == null) {
    		throw new BadRequestException("Ticket id is invalid or can not be null");
    	}
        return ticketRepository.findById(ticketId)
                .map(this::mapToDTO)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found"));
    }
    @Override
    public  List<TicketDTO>  getTicketsByEvent(Long eventId) {
    	log.info("Fetching Tickets by event ID: {}", eventId);
    	
    	if(eventId == null) {
    		throw new BadRequestException("Event Id is Invalid or can not be null");
    	}
    	 List<TicketDTO> ticketList = ticketRepository.findByEventId(eventId)
    												 .stream()
    												 .map(this::mapToDTO)
    												 .toList();
    	 if(ticketList.isEmpty()) {
    		 throw new RuntimeException("No tickets are booked");
    	 }
    	 return ticketList;
    	 
    }
    
    @Override
    public List<TicketDTO> getAllTickets() {
    	log.info("Fetching All Tickets : ");
    List<TicketDTO> ticketList = ticketRepository.findAll()
    												.stream()
    												.map(this::mapToDTO)
    												.toList();
    	if(ticketList.isEmpty()) {
    		throw new RuntimeException("No tickets are booked");
    	}
    	return ticketList;
    }

    private TicketDTO mapToDTO(Ticket ticket) {
          return TicketDTO.builder()
         .id(ticket.getId())
         .eventId(ticket.getEventId())
         .eventName(ticket.getEventName())
         .userId(ticket.getUserId())
         .username(ticket.getUsername())
         .bookingTime(ticket.getBookingTime())
         .build();
         			
    }


}