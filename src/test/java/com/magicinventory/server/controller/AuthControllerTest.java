package com.magicinventory.server.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.magicinventory.server.dto.LoginRequest;
import com.magicinventory.server.dto.RegisterRequest;
import com.magicinventory.server.dto.UserDTO;
import com.magicinventory.server.model.Role;
import com.magicinventory.server.model.User;
import com.magicinventory.server.repository.UserRepository;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AuthControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private UserRepository userRepository;

        @BeforeEach
        public void setUp() {
                userRepository.deleteAll();
        }

        @Test
        public void testRegister_ValidUser() throws Exception {
                RegisterRequest request = new RegisterRequest("newuser", "password123", Role.USER);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.token").exists())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("newuser"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.role").value("USER"));
        }

        @Test
        public void testRegister_DuplicateUsername() throws Exception {
                RegisterRequest request = new RegisterRequest("existinguser", "password123", Role.USER);
                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(MockMvcResultMatchers.status().isConflict());
        }

        @Test
        public void testRegister_MissingFields() throws Exception {
                RegisterRequest request = new RegisterRequest(null, "password123", Role.USER);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testLogin_ValidCredentials() throws Exception {
                String rawPassword = "password123";

                User existingUser = User.builder()
                                .id("user-id")
                                .username("testuser")
                                .password(rawPassword)
                                .role(Role.USER)
                                .enabled(true)
                                .build();

                LoginRequest request = new LoginRequest("testuser", rawPassword);

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(existingUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.token").exists())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("testuser"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.role").value("USER"));
        }

        @Test
        public void testLogin_InvalidCredentials() throws Exception {
                LoginRequest request = new LoginRequest("nonexistent", "wrongpassword");

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        }

        @Test
        public void testLogin_MissingFields() throws Exception {
                LoginRequest request = new LoginRequest(null, "password123");

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testProtectedEndpoint_WithoutAuth() throws Exception {
                mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/inventory/items"))
                                .andExpect(MockMvcResultMatchers.status().isForbidden());
        }

        @Test
        public void testGetUserDetails_Success() throws Exception {
                User activeUser = User.builder()
                                .username("testuser")
                                .password("password")
                                .role(Role.USER)
                                .enabled(true)
                                .build();

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(activeUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/users/me")
                                .with(user(activeUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("testuser"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.role").value("USER"));
        }

        @Test
        public void testGetUserDetails_NotFound() throws Exception {
                User activeUser = User.builder()
                                .username("nonexistent")
                                .password("password")
                                .role(Role.USER)
                                .enabled(true)
                                .build();

                mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/users/me")
                                .with(user(activeUser)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testUpdateUserDetails_Success() throws Exception {
                User activeUser = User.builder()
                                .username("testuser")
                                .password("oldpassword")
                                .role(Role.USER)
                                .enabled(true)
                                .build();               

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(activeUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                String response = mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/users/me")
                                .with(user(activeUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                UserDTO userDTO = objectMapper.readValue(response, UserDTO.class);
                UserDTO updateRequest = UserDTO.builder()
                                .id(userDTO.getId())
                                .username("testuser")
                                .password("newpassword")
                                .enabled(false)
                                .build();
                activeUser.setId(userDTO.getId());

                mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/auth/users/me")
                                .with(user(activeUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("testuser"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.enabled").value(true));
        }

        @Test
        public void testUpdateUserDetailsByAdmin_Success() throws Exception {
                User adminUser = User.builder()
                                .username("admin")
                                .password("password")
                                .role(Role.ADMIN)
                                .enabled(true)
                                .build();

                User targetUser = User.builder()
                                .username("targetuser")
                                .password("password")
                                .role(Role.USER)
                                .enabled(true)
                                .build();
                UserDTO updateRequest = UserDTO.builder()
                                .username("targetuser")
                                .role(Role.USER)
                                .enabled(false)
                                .build();

                userRepository.save(adminUser);
                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(targetUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                String response = mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/users?username=targetuser")
                                .with(user(adminUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                List<UserDTO> userDTOs = objectMapper.readValue(response, new TypeReference<List<UserDTO>>() {});
                UserDTO userDTO = userDTOs.get(0);
                updateRequest.setId(userDTO.getId());

                mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/auth/users/" + updateRequest.getId())
                                .with(user(adminUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("targetuser"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.role").value("USER"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.enabled").value(false));
        }

        @Test
        public void testUpdateDisabledUser_invalid() throws Exception {
                User adminUser = User.builder()
                                .username("admin")
                                .password("password")
                                .role(Role.ADMIN)
                                .enabled(true)
                                .build();

                User targetUser = User.builder()
                                .username("targetuser")
                                .password("password")
                                .role(Role.USER)
                                .build();
                UserDTO updateRequest = UserDTO.builder()
                                .username("targetuser")
                                .role(Role.USER)
                                .enabled(false)
                                .build();

                userRepository.save(adminUser);
                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(targetUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                String response = mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/users?username=targetuser")
                                .with(user(adminUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                List<UserDTO> userDTOs = objectMapper.readValue(response, new TypeReference<List<UserDTO>>() {});
                UserDTO userDTO = userDTOs.get(0);
                updateRequest.setId(userDTO.getId());

                mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/auth/users/" + updateRequest.getId())
                                .with(user(adminUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("targetuser"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.enabled").value(false));

                mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/auth/users/me")
                                .with(user(targetUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testUpdateOtherUser_invalid() throws Exception {
                User oneUser = User.builder()
                                .username("user")
                                .password("password")
                                .role(Role.USER)
                                .enabled(true)
                                .build();

                User targetUser = User.builder()
                                .username("targetuser")
                                .password("password2")
                                .role(Role.USER)
                                .enabled(false)
                                .build();
                UserDTO updateRequest = UserDTO.builder()
                                .username("targetuser")
                                .password("password3")
                                .role(Role.USER)
                                .enabled(true)
                                .build();

                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(oneUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());
                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(targetUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/auth/users/me")
                                .with(user(oneUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testUpdateDisabledUserByAdmin_valid() throws Exception {
                User adminUser = User.builder()
                                .username("admin")
                                .password("password")
                                .role(Role.ADMIN)
                                .enabled(true)
                                .build();

                User targetUser = User.builder()
                                .username("targetuser")
                                .password("password")
                                .role(Role.USER)
                                .enabled(false)
                                .build();
                UserDTO updateRequest = UserDTO.builder()
                                .username("targetuser")
                                .role(Role.USER)
                                .enabled(true)
                                .build();

                userRepository.save(adminUser);
                mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(targetUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());

                String response = mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/users?username=targetuser")
                                .with(user(adminUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                List<UserDTO> userDTOs = objectMapper.readValue(response, new TypeReference<List<UserDTO>>() {});
                UserDTO userDTO = userDTOs.get(0);
                updateRequest.setId(userDTO.getId());

                mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/auth/users/" + updateRequest.getId())
                                .with(user(adminUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("targetuser"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.role").value("USER"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.enabled").value(true));
        }

        @Test
        public void testUpdateUserDetailsByAdmin_NotAdmin() throws Exception {
                User regularUser = User.builder()
                                .username("user")
                                .password("password")
                                .role(Role.USER)
                                .enabled(true)
                                .build();

                UserDTO updateRequest = UserDTO.builder()
                                .username("targetuser")
                                .build();

                mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/auth/users/" + updateRequest.getUsername())
                                .with(user(regularUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest)))
                                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
        }
}
