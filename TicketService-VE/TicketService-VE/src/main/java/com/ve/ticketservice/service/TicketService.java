package com.ve.ticketservice.service;

import java.util.List;

import com.ve.ticketservice.dto.TicketDTO;
import com.ve.ticketservice.entity.Ticket;

public interface TicketService {
    TicketDTO bookTicket(Long eventId, Long userId);
    List<TicketDTO> getTicketsByUser(Long userId);
    TicketDTO getTicketById(Long id);
    List<TicketDTO>  getTicketsByEvent(Long eventId);
	 List<TicketDTO>  getAllTickets();
}
