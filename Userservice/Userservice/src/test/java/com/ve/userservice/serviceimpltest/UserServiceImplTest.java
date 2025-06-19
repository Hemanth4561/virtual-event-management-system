package com.ve.userservice.serviceimpltest;

import com.ve.userservice.dto.UserDTO;
import com.ve.userservice.entity.Role;
import com.ve.userservice.entity.User;
import com.ve.userservice.exception.BadRequestException;
import com.ve.userservice.exception.UserNotFoundException;
import com.ve.userservice.repository.UserRepository;
import com.ve.userservice.service.UserServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserServiceImplTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private User user;
    private UserDTO userDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = User.builder()
                .id(1L)
                .username("hemanth")
                .email("hemanth@gmail.com")
                .role(Role.ATTENDEE)
                .password("encodedPass")
                .build();

        userDTO = UserDTO.builder()
                .id(1L)
                .username("hemanth")
                .email("hemanth@gmail.com")
                .role(Role.ATTENDEE)
                .password("rawPass")
                .build();
    }

    @Test
    void testGetUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        UserDTO result = userService.getUserById(1L);
        assertEquals("hemanth", result.getUsername());
    }

    @Test
    void testGetUserById_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void testCreateUser_Success() {
        when(passwordEncoder.encode("rawPass")).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserDTO result = userService.createUser(userDTO);
        assertEquals("hemanth", result.getUsername());
    }

    @Test
    void testCreateUser_EncodesPassword() {
        when(passwordEncoder.encode("rawPass")).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            assertEquals("encodedPass", savedUser.getPassword());
            return savedUser;
        });

        userService.createUser(userDTO);
    }

    @Test
    void testGetAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(user));
        List<UserDTO> users = userService.getAllUsers();
        assertEquals(1, users.size());
    }

    @Test
    void testGetUserByUsername_Success() {
        when(userRepository.findByUsername("hemanth")).thenReturn(Optional.of(user));
        UserDTO result = userService.getUserByUsername("hemanth");
        assertEquals("hemanth", result.getUsername());
    }

    @Test
    void testGetUserByUsername_NotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.getUserByUsername("unknown"));
    }

    @Test
    void testUpdateUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserDTO updated = userService.updateUser(userDTO);
        assertEquals("hemanth", updated.getUsername());
    }

    @Test
    void testUpdateUser_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.updateUser(userDTO));
    }

    @Test
    void testDeleteUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        UserDTO deleted = userService.deleteUser(1L);
        assertEquals("hemanth", deleted.getUsername());
    }

    @Test
    void testDeleteUser_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(1L));
    }

    @Test
    void testUpdatePassword_Success() {
        when(userRepository.findByUsername("hemanth")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedPass")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("newEncodedPass");
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserDTO result = userService.updatePassword("hemanth", "oldPass", "newPass");
        assertEquals("newPass", result.getPassword());
    }

    @Test
    void testUpdatePassword_Failure() {
        when(userRepository.findByUsername("hemanth")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongOldPass", "encodedPass")).thenReturn(false);

        assertThrows(BadRequestException.class, () ->
                userService.updatePassword("hemanth", "wrongOldPass", "newPass"));
    }

    @Test
    void testUpdatePassword_UserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () ->
                userService.updatePassword("nonexistent", "oldPass", "newPass"));
    }
}
