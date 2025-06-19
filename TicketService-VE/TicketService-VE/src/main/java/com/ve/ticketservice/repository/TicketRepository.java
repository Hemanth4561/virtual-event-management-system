package com.ve.ticketservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ve.ticketservice.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

	List<Ticket> findByUserId(Long userId);
//	Optional<Ticket>findById(Long id);

	List<Ticket> findByEventId(Long eventId);
}
