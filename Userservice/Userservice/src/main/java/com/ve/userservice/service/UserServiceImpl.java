package com.ve.userservice.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ve.userservice.dto.UserDTO;
import com.ve.userservice.entity.User;
import com.ve.userservice.exception.BadRequestException;
import com.ve.userservice.exception.UserNotFoundException;
import com.ve.userservice.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor

public class UserServiceImpl implements UserService {

	Logger log=LoggerFactory.getLogger(UserServiceImpl.class);
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDTO getUserById(Long id) {
        log.info("Fetching user by ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        return mapToDTO(user);
    }

    @Override
    public UserDTO createUser(UserDTO userDTO) {
        log.info("Creating user: {}", userDTO.getUsername());
        User user = mapToEntity(userDTO);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user = userRepository.save(user);
        return mapToDTO(user);
    }

    @Override
    public List<UserDTO> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UserDTO getUserByUsername(String username) {
        log.info("Fetching user by username: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        return mapToDTO(user);
    }

    @Override
    public UserDTO updateUser(UserDTO userDTO) {
        log.info("Updating user ID: {}", userDTO.getId());
        User user = userRepository.findById(userDTO.getId())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());
        user.setRole(userDTO.getRole());
        userRepository.save(user);
        return mapToDTO(user);
    }

    @Override
    public UserDTO deleteUser(Long id) {
        log.warn("Deleting user with ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        userRepository.delete(user);
        return mapToDTO(user);
    }

    @Override
    public UserDTO updatePassword(String username, String oldPassword, String newPassword) {
        log.info("Updating password for user: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (passwordEncoder.matches(oldPassword, user.getPassword())) {
            user.setPassword(passwordEncoder.encode(newPassword));
            UserDTO userDTO = mapToDTO(userRepository.save(user));
            userDTO.setPassword(newPassword); 
            log.info("Password updated successfully for user: {}", username);
            return userDTO;
        } else {
            log.error("Password mismatch for user: {}", username);
            throw new BadRequestException("Old password is not matched");
        }
    }

    private UserDTO mapToDTO(User user) {
    	return UserDTO.builder()
    			.id(user.getId())
    			.username(user.getUsername())
    			.email(user.getEmail())
    			.role(user.getRole())
    			.build();
    }

    private User mapToEntity(UserDTO dto) {
        return User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .role(dto.getRole())
                .password(dto.getPassword())
                .build();
    }
}