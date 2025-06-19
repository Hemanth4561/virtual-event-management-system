package com.ve.ticketservice.exception;



public class TicketNotFoundException extends RuntimeException {
	public TicketNotFoundException(String message) {
		super(message);
	}
}

