package com.magicinventory.server.dto;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.magicinventory.server.model.Item;
import com.fasterxml.jackson.core.JsonProcessingException;

@Getter
@Setter
public class ItemDTO {
    private String id;
    private String name;
    private String category;
    private LocalDate datetime;
    private String location;
    private String description;
    private String imageId;
    private String userId;
    private HashMap<String, String> additionalData;

    public ItemDTO() {
    }

    public ItemDTO(String id, String name, String category, LocalDate datetime, String location, String description,
            String imageId, String userId, HashMap<String, String> additionalData) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.datetime = datetime;
        this.location = location;
        this.description = description;
        this.imageId = imageId;
        this.userId = userId;
        this.additionalData = additionalData;
    }

    public ItemDTO(Item item) {
        this.id = item.getId();
        this.name = item.getName();
        this.category = item.getCategory();
        this.datetime = item.getDatetime();
        this.location = item.getLocation();
        this.description = item.getDescription();
        this.imageId = item.getImageId();
        this.userId = item.getUserId();
        this.additionalData = item.getAdditionalData();
    }

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    // Parse String Json to ItemDTO
    public static ItemDTO parseString(String json) {
        try {
            return objectMapper.readValue(json, ItemDTO.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error parsing JSON to ItemDTO", e);
        }
    }

    public String getMainInformation() {
        StringBuilder sb = new StringBuilder();
        if (name != null && !name.isEmpty()) sb.append("Name: ").append(name).append("\n");
        if (category != null && !category.isEmpty()) sb.append("Category: ").append(category).append("\n");
        if (location != null && !location.isEmpty()) sb.append("Location: ").append(location).append("\n");
        if (description != null && !description.isEmpty()) sb.append("Description: ").append(description).append("\n");
        if (additionalData != null && !additionalData.isEmpty()) {
            sb.append("\nAdditional Data: {");
            for (Map.Entry<String, String> entry : additionalData.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null || entry.getKey().isEmpty() || entry.getValue().isEmpty()) continue;
                sb.append(entry.getKey()).append(": ").append(entry.getValue()).append(", ");
            }
            sb.delete(sb.length() - 2, sb.length());
            sb.append("}");
        }
        return sb.toString();
    }
}
