package com.ve.ticketservice.controller;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ve.ticketservice.dto.CreatePaymentRequest;
import com.ve.ticketservice.dto.PaymentDTO;
import com.ve.ticketservice.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    
    @GetMapping("/public")
    public ResponseEntity<String> home() {
    	return ResponseEntity.ok("Payments home end point");
    }

    @PreAuthorize("hasAnyRole('ATTENDEE','ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<PaymentDTO> createPayment(@RequestBody CreatePaymentRequest request) {
        PaymentDTO paymentDTO = paymentService.createPayment(request.getTicketIds(), request.getAmount());
        return new ResponseEntity<>(paymentDTO, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('ATTENDEE','ADMIN')")
    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<PaymentDTO> getPaymentsByTicket(@PathVariable Long ticketId) {
         PaymentDTO paymentsByTicket = paymentService.getPaymentsByTicket(ticketId);
         return new ResponseEntity<PaymentDTO>(paymentsByTicket,HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN')")
    @GetMapping("/paymentById/{id}")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable Long id) {
        PaymentDTO paymentById = paymentService.getPaymentById(id);
        return new ResponseEntity<PaymentDTO>(paymentById,HttpStatus.OK);
    }
    @PreAuthorize("hasAnyRole('ORGANIZER','ADMIN','ATTENDEE')")
    @GetMapping("/paymentByDate/{dateTime}")
    public ResponseEntity<PaymentDTO> getPaymentByDate(@PathVariable LocalDateTime dateTime) {
    	PaymentDTO paymentById = paymentService.getPaymentByPaymentTime(dateTime);
    	return new ResponseEntity<PaymentDTO>(paymentById,HttpStatus.OK);
    }
}





