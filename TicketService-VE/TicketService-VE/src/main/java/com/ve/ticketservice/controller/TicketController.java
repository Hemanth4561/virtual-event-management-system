package com.ve.ticketservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ve.ticketservice.dto.TicketDTO;
import com.ve.ticketservice.entity.Ticket;
import com.ve.ticketservice.service.TicketService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ticket")
@RequiredArgsConstructor
public class TicketController {

	private final TicketService ticketService;

	@GetMapping("/public")
	public ResponseEntity<String> home() {
		return new ResponseEntity<String>("ticket Home", HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMIN','ATTENDEE')")
	@PostMapping("/book")
	public ResponseEntity<TicketDTO> bookTicket(@RequestParam Long eventId, @RequestParam Long userId) {
		TicketDTO ticket = ticketService.bookTicket(eventId, userId);
		return new ResponseEntity<TicketDTO>(ticket, HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN','ORGANIZER')")
	@GetMapping("/user/{userId}")
	public ResponseEntity<List<TicketDTO>> getTicketsByUser(@PathVariable Long userId) {
		List<TicketDTO> ticketsByUser = ticketService.getTicketsByUser(userId);
		return new ResponseEntity<List<TicketDTO>>(ticketsByUser, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMIN','ATTENDEE','ORGANIZER')")
	@GetMapping("ticketId/{id}")
	public ResponseEntity<TicketDTO> getTicketById(@PathVariable Long id) {
		TicketDTO byId = ticketService.getTicketById(id);
		return new ResponseEntity<TicketDTO>(byId, HttpStatus.OK);

	}
	
	
	@PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
	@GetMapping("/allTickets/{eventId}")
	public ResponseEntity<List<TicketDTO>> getTicketsByEventId(@PathVariable Long eventId) {
	       List<TicketDTO> ticketsByEvent = ticketService.getTicketsByEvent(eventId);
	       return new ResponseEntity<List<TicketDTO>>(ticketsByEvent, HttpStatus.OK);
	
	}


}