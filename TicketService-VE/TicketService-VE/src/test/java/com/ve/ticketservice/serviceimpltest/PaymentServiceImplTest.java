package com.ve.ticketservice.serviceimpltest;

import com.ve.ticketservice.dto.PaymentDTO;
import com.ve.ticketservice.entity.Payment;
import com.ve.ticketservice.entity.Ticket;
import com.ve.ticketservice.exception.PaymentNotFoundException;
import com.ve.ticketservice.exception.TicketNotFoundException;
import com.ve.ticketservice.repository.PaymentRepository;
import com.ve.ticketservice.repository.TicketRepository;
import com.ve.ticketservice.service.PaymentServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PaymentServiceImplTest {

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private TicketRepository ticketRepository; 

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
	void testCreatePayment_Success() {
		Ticket ticket1 = Ticket.builder().id(1L).build();
		Ticket ticket2 = Ticket.builder().id(2L).build();
		List<Long> ticketIds = List.of(1L, 2L);
		List<Ticket> tickets = List.of(ticket1, ticket2);
		Payment payment = Payment.builder()
				.amount(200.0)
				.paymentTime(LocalDateTime.now())
				.paymentStatus("COMPLETED")
				.tickets(List.of(ticket1, ticket2))
				.build();

		when(ticketRepository.findAllById(ticketIds)).thenReturn(tickets);
		when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

		PaymentDTO result = paymentService.createPayment(ticketIds, 200.0);

		assertNotNull(result);
		assertEquals(200.0, result.getAmount());
		assertEquals(2, result.getTicketIds().size());
		verify(ticketRepository, times(2)).save(any(Ticket.class));
	}


    @Test
    void testCreatePayment_TicketsNotFound() {
        when(ticketRepository.findAllById(anyList())).thenReturn(Collections.emptyList());

        assertThrows(TicketNotFoundException.class, () -> {
            paymentService.createPayment(List.of(1L, 2L), 100.0);
        });
    }

    @Test
    void testGetPaymentsByTicket_Success() {
        Ticket ticket =  Ticket.builder().id(1L).build();
        Payment payment = new Payment();
        payment.setId(101L);
        payment.setAmount(150.0);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setPaymentStatus("COMPLETED");
        payment.setTickets(List.of(ticket));
        ticket.setPayment(payment);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        PaymentDTO result = paymentService.getPaymentsByTicket(1L);

        assertNotNull(result);
        assertEquals(101L, result.getId());
    }

    @Test
    void testGetPaymentsByTicket_NotFound() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TicketNotFoundException.class, () -> {
            paymentService.getPaymentsByTicket(1L);
        });
    }

    @Test
    void testGetPaymentById_Success() {
        Payment payment = new Payment();
        Ticket ticket = Ticket.builder().id(1L).build();
        payment.setId(200L);
        payment.setAmount(300.0);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setPaymentStatus("COMPLETED");
        payment.setTickets(List.of(ticket));

        when(paymentRepository.findById(200L)).thenReturn(Optional.of(payment));

        PaymentDTO result = paymentService.getPaymentById(200L);

        assertNotNull(result);
        assertEquals(300.0, result.getAmount());
    }

    @Test
    void testGetPaymentById_NotFound() {
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(PaymentNotFoundException.class, () -> {
            paymentService.getPaymentById(999L);
        });
    }
    @Test
    void testGetPaymentByPaymentTime_Success() {
        LocalDateTime paymentTime = LocalDateTime.of(2025, 6, 17, 10, 0);
        Ticket ticket = Ticket.builder().id(1L).build();

        Payment payment = Payment.builder()
        		.id(1L)
        		.amount(100.0)
        		.paymentTime(paymentTime)
        		.paymentStatus("COMPLETED")
        		.tickets(List.of(ticket))
        		.build();

        when(paymentRepository.findByPaymentTime(paymentTime)).thenReturn(Optional.of(payment));

        PaymentDTO result = paymentService.getPaymentByPaymentTime(paymentTime);

        assertNotNull(result);
        assertEquals(100.0, result.getAmount());
    }

    @Test
    void testGetPaymentByPaymentTime_NotFound() {
        LocalDateTime paymentTime = LocalDateTime.of(2025, 6, 17, 10, 0);
        when(paymentRepository.findByPaymentTime(paymentTime)).thenReturn(Optional.empty());

        assertThrows(PaymentNotFoundException.class, () -> {
            paymentService.getPaymentByPaymentTime(paymentTime);
        });
    }

    @Test
    void testGetPaymentByPaymentTime_NullInput() {
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.getPaymentByPaymentTime(null);
        });
    }

}
