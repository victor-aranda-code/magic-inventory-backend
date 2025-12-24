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
    private HashMap<String, String> additionalData;
    
    public ItemDTO() {
    }
}
