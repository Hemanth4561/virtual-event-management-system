package com.ve.ticketservice.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreatePaymentRequest {
    private List<Long> ticketIds;
    private Double amount;
}
