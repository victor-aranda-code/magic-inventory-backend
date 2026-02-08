package com.magicinventory.server.model;

import java.time.LocalDate;
import java.util.HashMap;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.magicinventory.server.dto.ItemDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@Document
public class Item {
    @Id
    private String id;
    @TextIndexed
    private String name;
    @TextIndexed
    private String category;
    private LocalDate datetime;
    @TextIndexed
    private String location;
    @TextIndexed
    private String description;
    private String imageId;
    private String userId;
    private java.util.List<Double> embedding;
    @org.springframework.data.annotation.Transient
    private Double score;

    public Item(String id) {
        this.id = id;
    }

    public Item(ItemDTO itemDTO) {
        this.id = itemDTO.getId();
        this.name = itemDTO.getName();
        this.category = itemDTO.getCategory();
        this.datetime = itemDTO.getDatetime();
        this.location = itemDTO.getLocation();
        this.description = itemDTO.getDescription();
        this.imageId = itemDTO.getImageId();
        this.userId = itemDTO.getUserId();
        this.additionalData = itemDTO.getAdditionalData();
    }

    @Builder.Default
    private HashMap<String, String> additionalData = new HashMap<>();
}
