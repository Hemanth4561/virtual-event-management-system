package com.ve.userservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ve.userservice.dto.UserDTO;
import com.ve.userservice.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

	@Autowired
    private UserService userService;
	
    //	default end point 
	@GetMapping
	public ResponseEntity<String> home(){
		return new ResponseEntity<>("Welcome to home",HttpStatus.OK);
	}
	
	
    // Public registration endpoint
    @PostMapping("/register")
    public ResponseEntity<UserDTO> registerUser(@RequestBody @Valid UserDTO userDTO) {
        return new ResponseEntity<>(userService.createUser(userDTO), HttpStatus.CREATED);
    }

    // Secured endpoint - accessible by authenticated users
    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return new ResponseEntity<>(userService.getUserByUsername(username), HttpStatus.OK);
    }

    // Admin-only endpoint
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
    	return new ResponseEntity<>(userService.getAllUsers(), HttpStatus.OK);
    }

    // Admin or Organizer can fetch user by ID
    @PreAuthorize("hasAnyRole('ADMIN', 'ORGANIZER')")
    @GetMapping("/id/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
    	return new ResponseEntity<>(userService.getUserById(id), HttpStatus.OK);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN', 'ATTENDEE', 'ORGANIZER')")
    @GetMapping("/api/users/username/{username}")
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable String username, @RequestHeader HttpHeaders headers) {
        System.out.println("Authorization Header: " + headers.getFirst("Authorization"));
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }

    //  anyone can update their profile except password
    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER','ATTENDEE')")
    @PutMapping("/update")
    public ResponseEntity<UserDTO> updateUser(@RequestBody UserDTO userDTO) {
    	return new ResponseEntity<>(userService.updateUser(userDTO),HttpStatus.OK);
    }
    // Admin can delete user or orginizer    
    @PreAuthorize("hasAnyRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<UserDTO> deleteUser(@PathVariable Long id) {
    	return new ResponseEntity<>(userService.deleteUser(id),HttpStatus.OK);
    }
    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER','USER')")
    @PatchMapping("/updatePassword")
    public ResponseEntity<UserDTO> updatePassword(Authentication authentication,@RequestParam String oldPassword,@RequestParam String newPassword) {
    	return new ResponseEntity<>(userService.updatePassword(authentication.getName(),oldPassword,newPassword),HttpStatus.OK);
    }
    
//    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER','ATTENDEE')")
//    @GetMapping("/currentPassword")
//    public ResponseEntity<String> currentPassword(Authentication authentication) {
//    	return new ResponseEntity<>(userService.currentPassword(authentication.getName()),HttpStatus.OK);
//    }
    
    
}
