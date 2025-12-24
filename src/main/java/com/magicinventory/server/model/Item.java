package com.magicinventory.server.model;

import java.time.LocalDate;
import java.util.HashMap;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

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
    public Item(String id) {
        this.id = id;
    }
    @Builder.Default
    private HashMap<String, Object> additionalData = new HashMap<>();
}
