package com.ve.userservice.dto;

import com.ve.userservice.entity.Role;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String password;
    private Role role;
}

