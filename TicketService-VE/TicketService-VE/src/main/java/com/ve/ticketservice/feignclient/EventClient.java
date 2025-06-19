package com.ve.ticketservice.feignclient;

import com.ve.eventservice.dto.EventDTO;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "EVENTSERVICE-VE",configuration = FeignClientConfig.class)
public interface EventClient {

    @GetMapping("/api/events/{id}")
    EventDTO getEventById(@PathVariable("id") Long id);
}

