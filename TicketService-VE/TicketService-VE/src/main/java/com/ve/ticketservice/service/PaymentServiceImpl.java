package com.ve.ticketservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ve.ticketservice.dto.PaymentDTO;
import com.ve.ticketservice.entity.Payment;
import com.ve.ticketservice.entity.Ticket;
import com.ve.ticketservice.exception.PaymentNotFoundException;
import com.ve.ticketservice.exception.TicketNotFoundException;
import com.ve.ticketservice.repository.PaymentRepository;
import com.ve.ticketservice.repository.TicketRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

	Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

	private final PaymentRepository paymentRepository;
	private final TicketRepository ticketRepository;

	@Override
	@Transactional
	public PaymentDTO createPayment(List<Long> ticketIds, Double amount) {
		List<Ticket> tickets = ticketRepository.findAllById(ticketIds);
		log.info("Creating the payment for ticketIds : {} ,amount {}", ticketIds, amount);
		if (tickets.isEmpty()) {
			throw new TicketNotFoundException("No valid tickets found for provided IDs");
		}

		Payment payment = Payment.builder()
								 .amount(amount)
								 .paymentTime(LocalDateTime.now())
								 .paymentStatus("COMPLETED")
								 .tickets(tickets)
								 .build();

		
//		1 st transaction
		Payment savedPayment = paymentRepository.save(payment);

//		2 nd transaction 
		tickets.forEach(ticket -> {
			ticket.setPayment(savedPayment);
			ticketRepository.save(ticket); 
		});

		return mapToDTO(savedPayment);
	}

	@Override
	public PaymentDTO getPaymentsByTicket(Long ticketId) {
		log.info("Fetch payments by ticket : {}", ticketId);
		Ticket ticket = ticketRepository.findById(ticketId)
				.orElseThrow(() -> new TicketNotFoundException("Ticket not found"));
		return mapToDTO(ticket.getPayment());
	}

	@Override
	public PaymentDTO getPaymentById(Long id) {
		log.info("Fetch payments by paymentId : {}", id);
		return paymentRepository.findById(id)
				.map(this::mapToDTO)
				.orElseThrow(() -> new PaymentNotFoundException("Payment not found"));
	}

	@Override
	public PaymentDTO getPaymentByPaymentTime(LocalDateTime date) {
		log.info("Fetch payments by paymentDate : {}", date);

		if (date == null) {
			throw new IllegalArgumentException("Payment time must not be null");
		}

		return paymentRepository.findByPaymentTime(date)
				.map(this::mapToDTO)
				.orElseThrow(() -> new PaymentNotFoundException("Payment not found"));
	}

	private PaymentDTO mapToDTO(Payment payment) {
		PaymentDTO dto = new PaymentDTO();
		dto.setId(payment.getId());
		dto.setAmount(payment.getAmount());
		dto.setPaymentTime(payment.getPaymentTime());
		dto.setPaymentStatus(payment.getPaymentStatus());
		dto.setTicketIds(payment.getTickets().stream().map(Ticket::getId).collect(Collectors.toList()));
		return dto;
	}

}
