package com.magicinventory.server.service;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.magicinventory.server.dto.LoginRequest;
import com.magicinventory.server.dto.RegisterRequest;
import com.magicinventory.server.dto.UserDTO;
import com.magicinventory.server.exception.RepositoryInventoryException;
import com.magicinventory.server.exception.UserException;
import com.magicinventory.server.model.Role;
import com.magicinventory.server.model.User;
import com.magicinventory.server.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    public User register(RegisterRequest user) {
        
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new UserException("User already exists");
        }

        User new_user = User.builder()
                .username(user.getUsername())
                .password(passwordEncoder.encode(user.getPassword()))
                .role(user.getRole())
                .enabled(true)
                .build();

        return userRepository.save(new_user);
    }

    public User login(LoginRequest user) {
        
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getUsername(),
                            user.getPassword()));
        } catch (BadCredentialsException e) {
            throw new UserException("Invalid username or password");
        }

        User userFound = userRepository.findByUsername(user.getUsername())
                .orElse(null);

        if (userFound == null) {
            throw new UserException("User not found");
        }
        if (!userFound.isEnabled()) {
            throw new UserException("User is disabled");
        }
        
        return userFound;
    }
    
    public User getUserDetails(String username) {
        User userFound = userRepository.findByUsername(username)
                .orElse(null);

        if (userFound == null) {
            throw new UserException("User not found");
        }
        if (!userFound.isEnabled()) {
            throw new UserException("User is disabled");
        }
        
        return userFound;
    }

    public User updateUser(String username, UserDTO newUserProperties) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RepositoryInventoryException("User not authenticated");
        }
        Role role = ((User) authentication.getPrincipal()).getRole();
        
        User userFound = userRepository.findByUsername(username)
                .orElse(null);

        if (userFound == null) {
            throw new UserException("User not found");
        }
        if (!userFound.isEnabled() && role != Role.ADMIN) {
            throw new UserException("User is disabled");
        }
        //check new name does not exist already
        if (newUserProperties.getUsername() != null && !userFound.getUsername().equals(newUserProperties.getUsername())) {
            if (userRepository.existsByUsername(newUserProperties.getUsername())) {
                throw new UserException("User already exists");
            }
        }
        //Username, password and role can be modified by the user
        //Enable property is ignored since it is only modified by admin
        if (newUserProperties.getUsername() != null) {
            userFound.setUsername(newUserProperties.getUsername());
        }
        if (newUserProperties.getPassword() != null) {
            userFound.setPassword(passwordEncoder.encode(newUserProperties.getPassword()));
        }
        if (role == Role.ADMIN && newUserProperties.getRole() != null) {
            userFound.setRole(newUserProperties.getRole());
        }
        if (role == Role.ADMIN) {
            userFound.setEnabled(newUserProperties.isEnabled());
        }
               
        return userRepository.save(userFound);
    }
}
