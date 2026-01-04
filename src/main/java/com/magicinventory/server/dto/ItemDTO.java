package com.magicinventory.server.dto;

import java.time.LocalDate;
import java.util.HashMap;

import lombok.Getter;
import lombok.Setter;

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
    
    public ItemDTO(String id, String name, String category, LocalDate datetime, String location, String description, String imageId, String userId, HashMap<String, String> additionalData) {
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
}
