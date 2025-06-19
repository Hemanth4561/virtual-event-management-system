package com.ve.ticketservice.service;

import java.time.LocalDateTime;
import java.util.List;

import com.ve.ticketservice.dto.PaymentDTO;

public interface PaymentService {
    PaymentDTO getPaymentsByTicket(Long ticketId);
    PaymentDTO getPaymentById(Long id);
	PaymentDTO createPayment(List<Long> ticketIds, Double amount);
	PaymentDTO getPaymentByPaymentTime(LocalDateTime date);
}