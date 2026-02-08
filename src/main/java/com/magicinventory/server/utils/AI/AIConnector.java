package com.magicinventory.server.utils.ai;

import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.dto.ItemDTO;

public interface AIConnector {

    public String autocompleteMetadata(MultipartFile image, ItemDTO metadata);

    public java.util.List<Double> generateEmbedding(String text);
    
}
