package com.ve.userservice.service;



import java.util.List;

import com.ve.userservice.dto.UserDTO;

public interface UserService {
    UserDTO getUserById(Long id);
    UserDTO createUser(UserDTO userDTO);
    UserDTO updateUser(UserDTO userDTO);
    UserDTO updatePassword(String username,String oldPassword, String newPassword);
    UserDTO deleteUser(Long id);
    List<UserDTO> getAllUsers();
    UserDTO getUserByUsername(String username);
    
//	String currentPassword(String name);

}

