package com.ve.ticketservice.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TicketDTO {
    private Long id;
    private Long eventId;
    private String eventName;
    private Long userId;
    private String username;
    private LocalDateTime bookingTime;

    private List<PaymentDTO> payments;
}