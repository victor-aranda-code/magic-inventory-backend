package com.magicinventory.server.controller;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.HashMap;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import com.magicinventory.server.dto.ItemDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.mock.web.MockMultipartFile;
import com.magicinventory.server.model.Item;
import com.magicinventory.server.model.Role;
import com.magicinventory.server.model.User;

import org.junit.jupiter.api.BeforeEach;
import com.magicinventory.server.repository.InventoryRepository;
import com.magicinventory.server.repository.UserRepository;
import com.magicinventory.server.security.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class InventoryControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private JwtService jwtService;

        @Autowired
        private InventoryRepository inventoryRepository;

        @Autowired
        private UserRepository userRepository;

        private User testUser;
        private User adminUser;

        @BeforeEach
        public void setUp() {
                userRepository.deleteAll();
                testUser = User.builder()
                                .username("testuser")
                                .password("password")
                                .role(Role.USER)
                                .enabled(true)
                                .build();

                adminUser = User.builder()
                                .username("adminuser")
                                .password("password")
                                .role(Role.ADMIN)
                                .enabled(true)
                                .build();
                testUser = userRepository.save(testUser);
                adminUser = userRepository.save(adminUser);
                inventoryRepository.deleteAll();
        }

        @Test
        public void testAddItem_ValidItem() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                if (itemDTO != null) {
                        mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                        .content(objectMapper.writeValueAsString(itemDTO)))
                                        .andExpect(MockMvcResultMatchers.status().isOk())
                                        .andExpect(MockMvcResultMatchers.jsonPath("$.id").exists())
                                        .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(itemDTO.getName()))
                                        .andExpect(MockMvcResultMatchers.jsonPath("$.category")
                                                        .value(itemDTO.getCategory()))
                                        .andExpect(MockMvcResultMatchers.jsonPath("$.datetime").exists())
                                        .andExpect(MockMvcResultMatchers.jsonPath("$.location")
                                                        .value(itemDTO.getLocation()))
                                        .andExpect(MockMvcResultMatchers.jsonPath("$.description")
                                                        .value(itemDTO.getDescription()))
                                        .andExpect(MockMvcResultMatchers.jsonPath("$.imageId")
                                                        .value(itemDTO.getImageId()));
                }

        }

        @Test
        public void testAddItem_InvalidItem() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                itemDTO.setName(null);
                if (itemDTO != null) {
                        mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                        .content(objectMapper.writeValueAsString(itemDTO)))
                                        .andExpect(MockMvcResultMatchers.status().isBadRequest());
                }
        }

        @Test
        public void testAddImage_ValidImage() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.imageId").isEmpty())
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                String itemId = createdItem.getId();

                MockMultipartFile image = (MockMultipartFile) createValidImage();
                mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/images")
                                .file(image)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .param("itemId", itemId))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(itemId))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.imageId").exists());
        }

        @Test
        public void testAddImage_InvalidItem() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.imageId").isEmpty())
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                String itemId = createdItem.getId();

                MockMultipartFile image = (MockMultipartFile) createValidImage();

                mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/images")
                                .file(image)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .param("itemId", itemId + "1")) // different id
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testUpdateItem_ValidItem() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                String itemId = createdItem.getId();

                ItemDTO new_itemDTO = new ItemDTO();
                new_itemDTO.setId(itemId);
                new_itemDTO.setName("Updated Item");
                new_itemDTO.setCategory("Updated Category");
                new_itemDTO.setDatetime(LocalDate.now());
                new_itemDTO.setLocation("Updated Location");
                new_itemDTO.setDescription("Updated Description");
                new_itemDTO.setImageId(null);
                HashMap<String, String> additionalData = new HashMap<>();
                additionalData.put("UpdatedKey", "Updated Value");
                new_itemDTO.setAdditionalData(additionalData);

                mockMvc.perform(MockMvcRequestBuilders.put("/inventory/items/" + itemId)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new_itemDTO)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(new_itemDTO.getId()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(new_itemDTO.getName()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.category")
                                                .value(new_itemDTO.getCategory()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.datetime")
                                                .value(new_itemDTO.getDatetime().toString()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.location")
                                                .value(new_itemDTO.getLocation()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.description")
                                                .value(new_itemDTO.getDescription()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.imageId").value(new_itemDTO.getImageId()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.additionalData.UpdatedKey")
                                                .value(new_itemDTO.getAdditionalData().get("UpdatedKey")));
        }

        @Test
        public void testUpdateItem_InvalidItem() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                String itemId = createdItem.getId();

                ItemDTO new_itemDTO = new ItemDTO();
                new_itemDTO.setId(itemId + "1"); // wrong id
                new_itemDTO.setName("Updated Item");
                new_itemDTO.setCategory("Updated Category");
                new_itemDTO.setDatetime(LocalDate.now());
                new_itemDTO.setLocation("Updated Location");
                new_itemDTO.setDescription("Updated Description");
                new_itemDTO.setImageId(null);
                HashMap<String, String> additionalData = new HashMap<>();
                additionalData.put("UpdatedKey", "Updated Value");
                new_itemDTO.setAdditionalData(additionalData);

                mockMvc.perform(MockMvcRequestBuilders.put("/inventory/items/" + new_itemDTO.getId())
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new_itemDTO)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        /**
         * Test find items by string including in additional data
         * 
         * @throws Exception
         */
        @Test
        public void testFindItemsByString_valid() throws Exception {
                String searchValue = "Search Value unique";
                ItemDTO itemDTO = createValidItemDTO();
                itemDTO.setName(searchValue); // Ensure it's searchable
                itemDTO.getAdditionalData().put("Search Key", searchValue);
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();
                // Another item of another user
                mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(adminUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);

                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/items?search=" + searchValue)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(createdItem.getId()))
                                // length of json is one;
                                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1));
        }

        /**
         * Test find items by string including in additional data
         * 
         * @throws Exception
         */
        @Test
        public void testFindItemsByStringByAdmin_valid() throws Exception {
                String searchValue = "Search Value unique";
                ItemDTO itemDTO = createValidItemDTO();
                itemDTO.setName(searchValue); // Ensure it's searchable
                itemDTO.getAdditionalData().put("Search Key", searchValue);
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();
                // Another item of another user
                mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(adminUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);

                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/items?search=" + searchValue)
                                .header("Authorization", "Bearer " + jwtService.generateToken(adminUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(createdItem.getId()))
                                // length of json is one;
                                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(2));
        }

        @Test
        public void testFindItemsById_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/items/" + createdItem.getId())
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(createdItem.getId()));
        }

        @Test
        public void testFindItemsByIdByAdmin_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/items/" + createdItem.getId())
                                .header("Authorization", "Bearer " + jwtService.generateToken(adminUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(createdItem.getId()));
        }

        @Test
        public void testFindItemsById_invalid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                String itemId = "000111";
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/items/" + itemId)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testFindItemsByIdByUser_invalid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(adminUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                String itemId = "000111";
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/items/" + itemId)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testFindImageById_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String returnItem = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(returnItem, Item.class);
                String itemId = createdItem.getId();
                MockMultipartFile image = (MockMultipartFile) createValidImage();

                String result = mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/images")
                                .file(image)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .param("itemId", itemId))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                Item updatedItem = objectMapper.readValue(result, Item.class);

                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/images/" + updatedItem.getImageId())
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());
        }

        @Test
        public void testFindImageByIdByAdmin_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String returnItem = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(returnItem, Item.class);
                String itemId = createdItem.getId();
                MockMultipartFile image = (MockMultipartFile) createValidImage();

                String result = mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/images")
                                .file(image)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .param("itemId", itemId))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                Item updatedItem = objectMapper.readValue(result, Item.class);
                // execute as admin
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/images/" + updatedItem.getImageId())
                                .header("Authorization", "Bearer " + jwtService.generateToken(adminUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk());
        }

        @Test
        public void testFindImageById_invalid() throws Exception {
                String itemId = "000111";
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/images/" + itemId)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testDeleteItem_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String returnItem = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(returnItem, Item.class);
                String itemId = createdItem.getId();

                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/items/" + itemId)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.content().string(itemId));
        }

        @Test
        public void testDeleteItemByAdmin_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String returnItem = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(returnItem, Item.class);
                String itemId = createdItem.getId();

                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/items/" + itemId)
                                .header("Authorization", "Bearer " + jwtService.generateToken(adminUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.content().string(itemId));
        }

        @Test
        public void testDeleteItem_invalid() throws Exception {
                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/items/" + "000111")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testDeleteImage_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String returnItem = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(returnItem, Item.class);
                String itemId = createdItem.getId();

                MockMultipartFile image = (MockMultipartFile) createValidImage();

                String result = mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/images")
                                .file(image)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .param("itemId", itemId))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                Item updatedItem = objectMapper.readValue(result, Item.class);

                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/images/" + updatedItem.getImageId())
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.content().string(updatedItem.getImageId()));
        }

        @Test
        public void testDeleteImageByAdmin_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                String returnItem = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(returnItem, Item.class);
                String itemId = createdItem.getId();

                MockMultipartFile image = (MockMultipartFile) createValidImage();

                String result = mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/images")
                                .file(image)
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser))
                                .param("itemId", itemId))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                Item updatedItem = objectMapper.readValue(result, Item.class);

                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/images/" + updatedItem.getImageId())
                                .header("Authorization", "Bearer " + jwtService.generateToken(adminUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.content().string(updatedItem.getImageId()));
        }

        @Test
        public void testDeleteImage_invalid() throws Exception {
                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/images/" + "34234")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testFindAllItemsByUser_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                int numElem = 10;
                int numElemByUser = 5;
                for (int i = 0; i < numElem; i++) {
                        itemDTO.setName("Item " + i);
                        User user = i < numElemByUser ? testUser : adminUser;
                        mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                        .header("Authorization", "Bearer " + jwtService.generateToken(user))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(itemDTO)))
                                        .andReturn().getResponse().getContentAsString();
                }

                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(testUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(numElemByUser));
        }

        @Test
        public void testFindAllItemsByAdmin_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                int numElem = 10;
                int numElemByUser = 5;
                for (int i = 0; i < numElem; i++) {
                        itemDTO.setName("Item " + i);
                        User user = i < numElemByUser ? testUser : adminUser;
                        mockMvc.perform(MockMvcRequestBuilders.post("/inventory/items")
                                        .header("Authorization", "Bearer " + jwtService.generateToken(user))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(itemDTO)))
                                        .andReturn().getResponse().getContentAsString();
                }

                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/items")
                                .header("Authorization", "Bearer " + jwtService.generateToken(adminUser)))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(numElem));
        }

        private ItemDTO createValidItemDTO() {
                ItemDTO itemDTO = new ItemDTO();
                itemDTO.setName("Test Item");
                itemDTO.setCategory("Test Category");
                itemDTO.setDatetime(LocalDate.now());
                itemDTO.setLocation("Test Location");
                itemDTO.setDescription("Test Description");
                itemDTO.setImageId(null);
                HashMap<String, String> additionalData = new HashMap<>();
                additionalData.put("Test Key", "Test Value");
                itemDTO.setAdditionalData(additionalData);
                return itemDTO;
        }

        private MultipartFile createValidImage() throws Exception {
                // get image file from uploads folder
                File imageFile = new File("src/test/java/com/magicinventory/server/controller/test.png");
                return new MockMultipartFile("image", imageFile.getName(), "image/png",
                                Files.readAllBytes(imageFile.toPath()));
        }

}
