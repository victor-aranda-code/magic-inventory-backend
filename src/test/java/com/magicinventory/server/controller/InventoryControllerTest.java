package com.magicinventory.server.controller;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import com.magicinventory.server.dto.ItemDTO;
import com.magicinventory.server.exception.RepositoryInventoryException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.mock.web.MockMultipartFile;
import com.magicinventory.server.model.Item;
import org.junit.jupiter.api.BeforeEach;
import com.magicinventory.server.repository.InventoryRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class InventoryControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockBean
        private InventoryRepository inventoryRepository;

        @BeforeEach
        public void setUp() {
                inventoryRepository.deleteAll();
        }

        @Test
        public void testAddItem_ValidItem() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockItemWithId(itemDTO, "1");
                if (itemDTO != null) {
                        mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                        .contentType(MediaType.APPLICATION_JSON)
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
                        mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(itemDTO)))
                                        .andExpect(MockMvcResultMatchers.status().isBadRequest());
                }
        }

        @Test
        public void testAddImage_ValidImage() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockItemWithId(itemDTO, "1");
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.imageId").isEmpty())
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                String itemId = createdItem.getId();

                MockMultipartFile image = (MockMultipartFile) createValidImage();
                Mockito.when(inventoryRepository.findById(itemId)).thenReturn(Optional.of(createdItem));
                Mockito.when(inventoryRepository.addImage(Mockito.any(), Mockito.any(), Mockito.any()))
                                .thenReturn("123456789012345678901234");
                mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/image")
                                .file(image)
                                .param("itemId", itemId))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(itemId))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.imageId").exists());
        }

        @Test
        public void testAddImage_InvalidItem() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockItemWithId(itemDTO, "1");
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.imageId").isEmpty())
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                String itemId = createdItem.getId();

                MockMultipartFile image = (MockMultipartFile) createValidImage();
                Mockito.when(inventoryRepository.findById(itemId)).thenReturn(Optional.empty());

                mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/image")
                                .file(image)
                                .param("itemId", itemId + "1")) // different id
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testUpdateItem_ValidItem() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockItemWithId(itemDTO, "1");
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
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

                Mockito.when(inventoryRepository.findById(itemId)).thenReturn(Optional.of(createdItem));
                mockItemWithId(new_itemDTO, "1");
                mockMvc.perform(MockMvcRequestBuilders.put("/inventory/item")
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
                mockItemWithId(itemDTO, "1");
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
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

                Mockito.when(inventoryRepository.findById(itemId)).thenReturn(Optional.empty());
                mockMvc.perform(MockMvcRequestBuilders.put("/inventory/item")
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
                itemDTO.getAdditionalData().put("Search Key", searchValue);
                mockItemWithId(itemDTO, "1");
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                Mockito.when(inventoryRepository.findItemsByStringMatch(Mockito.anyString()))
                                .thenReturn(Collections.singletonList(createdItem));
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/item?search=" + searchValue))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value(createdItem.getId()))
                                // length of json is one;
                                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1));
        }

        @Test
        public void testFindItemsById_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockItemWithId(itemDTO, "1");
                String result = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(result, Item.class);
                Mockito.when(inventoryRepository.findById(createdItem.getId())).thenReturn(Optional.of(createdItem));
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/item/" + createdItem.getId()))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(createdItem.getId()));
        }

        @Test
        public void testFindItemsById_invalid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockItemWithId(itemDTO, "1");
                mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                String itemId = "000111";
                Mockito.when(inventoryRepository.findById(itemId)).thenReturn(Optional.empty());
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/item/" + itemId))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testFindImageById_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockItemWithId(itemDTO, "1");
                String returnItem = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(returnItem, Item.class);
                String itemId = createdItem.getId();
                MockMultipartFile image = (MockMultipartFile) createValidImage();
                Mockito.when(inventoryRepository.findById(itemId)).thenReturn(Optional.of(createdItem));
                Mockito.when(inventoryRepository.addImage(Mockito.any(), Mockito.any(), Mockito.any()))
                                .thenReturn(new String("123456"));
                String result = mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/image")
                                .file(image)
                                .param("itemId", itemId))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                Item updatedItem = objectMapper.readValue(result, Item.class);
                Mockito.when(inventoryRepository.getResourceById(updatedItem.getImageId()))
                                .thenReturn(new ByteArrayInputStream(image.getBytes()));
                Mockito.when(inventoryRepository.getNameByImageId(updatedItem.getImageId()))
                                .thenReturn("test.png");
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/image/" + updatedItem.getImageId()))
                                .andExpect(MockMvcResultMatchers.status().isOk());
        }

        @Test
        public void testFindImageById_invalid() throws Exception {
                String itemId = "000111";
                Mockito.when(inventoryRepository.getResourceById(Mockito.any())).thenThrow(new RepositoryInventoryException("Image doesn't exist."));
                Mockito.when(inventoryRepository.findById(itemId)).thenReturn(Optional.empty());
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/image/" + itemId))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testDeleteItem_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockItemWithId(itemDTO, "1");
                String returnItem = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(returnItem, Item.class);
                String itemId = createdItem.getId();
                Mockito.when(inventoryRepository.findById(itemId)).thenReturn(Optional.of(createdItem));
                Mockito.when(inventoryRepository.findByImageId(createdItem.getImageId()))
                                .thenReturn(new ArrayList<Item>());
                Mockito.doNothing().when(inventoryRepository).deleteById(itemId);
                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/item/" + itemId))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.content().string(itemId));
        }

        @Test
        public void testDeleteItem_invalid() throws Exception {
                Mockito.when(inventoryRepository.findById("000111")).thenReturn(Optional.empty());
                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/item/" + "000111"))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testDeleteImage_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                mockItemWithId(itemDTO, "1");
                String returnItem = mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(itemDTO)))
                                .andReturn().getResponse().getContentAsString();

                Item createdItem = objectMapper.readValue(returnItem, Item.class);
                String itemId = createdItem.getId();

                MockMultipartFile image = (MockMultipartFile) createValidImage();
                Mockito.when(inventoryRepository.findById(itemId)).thenReturn(Optional.of(createdItem));
                Mockito.when(inventoryRepository.addImage(Mockito.any(), Mockito.any(), Mockito.any()))
                                .thenReturn(new String("123456"));
                String result = mockMvc.perform(MockMvcRequestBuilders.multipart("/inventory/image")
                                .file(image)
                                .param("itemId", itemId))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn().getResponse().getContentAsString();

                Item updatedItem = objectMapper.readValue(result, Item.class);
                
                itemDTO.setImageId(updatedItem.getImageId());
                ArrayList<Item> items = new ArrayList<Item>();
                items.add(updatedItem);
                Mockito.when(inventoryRepository.findByImageId(updatedItem.getImageId()))
                                .thenReturn(items);
                Mockito.doNothing().when(inventoryRepository).deleteImageById(updatedItem.getImageId());
                Mockito.when(inventoryRepository.save(Mockito.any(Item.class))).thenReturn(updatedItem);
                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/image/" + updatedItem.getImageId()))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andExpect(MockMvcResultMatchers.content().string("123456"));
        }

        @Test
        public void testDeleteImage_invalid() throws Exception {
                Mockito.when(inventoryRepository.findById("34234")).thenReturn(Optional.empty());
                mockMvc.perform(MockMvcRequestBuilders.delete("/inventory/image/" + "34234"))
                                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        }

        @Test
        public void testFindAllItems_valid() throws Exception {
                ItemDTO itemDTO = createValidItemDTO();
                int numElem = 10;
                ArrayList<Item> items = new ArrayList<Item>();
                for (int i = 0; i < numElem; i++) {
                        mockItemWithId(itemDTO, i+"");
                        itemDTO.setId(i+"");
                        items.add(new Item(itemDTO));
                        mockMvc.perform(MockMvcRequestBuilders.post("/inventory/item")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(itemDTO)))
                                        .andReturn().getResponse().getContentAsString();
                }

                Mockito.when(inventoryRepository.findAll()).thenReturn(items);
                mockMvc.perform(MockMvcRequestBuilders.get("/inventory/item/all"))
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

        private void mockItemWithId(ItemDTO itemDTO, String id) {
                Item returnedItem = new Item(itemDTO);
                returnedItem.setId(id);
                Mockito.when(inventoryRepository.save(Mockito.any(Item.class))).thenReturn(returnedItem);
        }

}
