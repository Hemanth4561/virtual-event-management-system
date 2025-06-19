package com.ve.ticketservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "payment")
@EqualsAndHashCode(exclude = "payment")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long eventId;
    private String eventName;

    private Long userId;
    private String username;

    private LocalDateTime bookingTime;

    @ManyToOne
    @JoinColumn(name = "payment_id")
    private Payment payment;
}
