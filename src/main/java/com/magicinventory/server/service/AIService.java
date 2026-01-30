package com.magicinventory.server.service;

import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.dto.ItemDTO;
import com.magicinventory.server.utils.ai.AIConnector;
import com.magicinventory.server.utils.ai.AzureAIFoundryConnector;

import org.springframework.stereotype.Service;

@Service
public class AIService {

    private AIConnector aiConnector;

    public AIService() {
        this.aiConnector = new AzureAIFoundryConnector();
    }

    public java.util.List<Double> generateEmbedding(String text) {
        return aiConnector.generateEmbedding(text);
    }

    public ItemDTO autocompleteMetadata(MultipartFile image, ItemDTO metadata) {
        String result = aiConnector.autocompleteMetadata(image, metadata);

        try {
            ItemDTO itemDTO = ItemDTO.parseString(result);
            return itemDTO;
        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new RuntimeException("Error parsing JSON to ItemDTO", e);
        }
    }
}
