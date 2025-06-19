package com.ve.userservice.auth;


import com.ve.userservice.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponse {
    private String jwt;
    private Role role;
}

