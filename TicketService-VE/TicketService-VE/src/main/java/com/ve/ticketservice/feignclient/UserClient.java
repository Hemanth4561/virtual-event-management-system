package com.ve.ticketservice.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ve.userservice.dto.UserDTO;

@FeignClient(name = "USERSERVICE", configuration = FeignClientConfig.class )
public interface UserClient {

    @GetMapping("/api/users/id/{id}")
    UserDTO getUserById(@PathVariable("id") Long id);

    @GetMapping("/api/users/username/{name}")
    UserDTO getUserByUsername(@PathVariable("name") String name);
}

