package com.ve.ticketservice.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class PaymentDTO {
    private Long id;
    private Double amount;
    private LocalDateTime paymentTime;
    private String paymentStatus;
    private List<Long> ticketIds; 
}
