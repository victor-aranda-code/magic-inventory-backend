package com.magicinventory.server.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.magicinventory.server.dto.AuthResponse;
import com.magicinventory.server.dto.LoginRequest;
import com.magicinventory.server.dto.RegisterRequest;
import com.magicinventory.server.dto.UserDTO;
import com.magicinventory.server.model.Role;
import com.magicinventory.server.model.User;
import com.magicinventory.server.security.JwtService;
import com.magicinventory.server.service.AuthService;

@RestController
public class AuthController {

    private final AuthService authService;
    
    private final JwtService jwtService;

    public AuthController(
            AuthService authService,
            JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        if (request.getUsername() == null || request.getPassword() == null || request.getRole() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
        // Don't allow creating ADMIN roles by default
        if (request.getRole() == Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
        User newUser = null;
        try {
            newUser = authService.register(request);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }

        String token = jwtService.generateToken(newUser);

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .username(request.getUsername())
                .role(request.getRole())
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
        User user = null;
        try {
            user = authService.login(request);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        String token = jwtService.generateToken(user);

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/details")
    public ResponseEntity<UserDTO> getUserDetails(@AuthenticationPrincipal User activeUser) {
        try {
            User foundUser = authService.getUserDetails(activeUser.getUsername());

            UserDTO userDTO = UserDTO.builder()
                    .username(foundUser.getUsername())
                    .password(foundUser.getPassword())
                    .role(foundUser.getRole())
                    .enabled(foundUser.isEnabled())
                    .build();
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PutMapping("/user/details")
    public ResponseEntity<UserDTO> updateUserDetails(@AuthenticationPrincipal User activeUser, @RequestBody UserDTO newUserProperties) {
        try {
            User updatedUser = authService.updateUser(activeUser.getUsername(), newUserProperties);


            UserDTO userDTO = UserDTO.builder()
                    .username(updatedUser.getUsername())
                    .password(updatedUser.getPassword())
                    .role(updatedUser.getRole())
                    .enabled(updatedUser.isEnabled())
                    .build();
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @GetMapping("/admin/user/details")
    public ResponseEntity<UserDTO> getUserDetailsByAdmin(@AuthenticationPrincipal User activeUser) {
        try {
            if (activeUser.getRole() != Role.ADMIN) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            }
            User foundUser = authService.getUserDetails(activeUser.getUsername());

            UserDTO userDTO = UserDTO.builder()
                    .username(foundUser.getUsername())
                    .password(foundUser.getPassword())
                    .role(foundUser.getRole())
                    .enabled(foundUser.isEnabled())
                    .build();
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    /**
     * Update user details by admin. Can be its own details or another user details.
     * @param activeUser current admin logged in
     * @param newUserProperties user details to update
     * @return updated user details
     */
    @PutMapping("/admin/user/details")
    public ResponseEntity<UserDTO> updateUserDetailsByAdmin(@AuthenticationPrincipal User activeUser, @RequestBody UserDTO newUserProperties) {
        try {
            if (activeUser.getRole() != Role.ADMIN) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            }
            User updatedUser = authService.updateUser(newUserProperties.getUsername(), newUserProperties);


            UserDTO userDTO = UserDTO.builder()
                    .username(updatedUser.getUsername())
                    .password(updatedUser.getPassword())
                    .role(updatedUser.getRole())
                    .enabled(updatedUser.isEnabled())
                    .build();
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }
}
