
package com.magicinventory.server.service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.exception.RepositoryInventoryException;
import com.magicinventory.server.model.Item;
import com.magicinventory.server.repository.InventoryRepository;

@Service
public class InventoryService {
    @Autowired
    private InventoryRepository inventoryRepository;
    private final Path rootLocation = Paths.get("uploads");

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage", e);
        }
    }

    public String addImage(String item_id, MultipartFile image) throws IOException {
        if (image.isEmpty()) {
            throw new IOException("Failed to store empty file.");
        }

        Optional<Item> item_related = inventoryRepository.findById(item_id);
        if (item_related.isEmpty()) {
            throw new IOException("Item doesn't exist.");
        }
        // Generate unique filename
        String extension = getExtensionFromContentType(image.getContentType());
        String filename = UUID.randomUUID().toString() + extension;

        // metadata
        Map<String, Object> additionalData = new HashMap<>();
        additionalData.put("contentType", image.getContentType());

        String image_id = inventoryRepository.addImage(image.getInputStream(), filename, additionalData);

        Item item = item_related.get();
        item.setImageId(image_id);
        inventoryRepository.save(item);

        return filename;
    }

    public String addMetadata(Item metadata) {
        Item updatedMetadata = inventoryRepository.save(metadata);
        return updatedMetadata.getId();
    }

    public boolean deleteImageById(String id) {
        inventoryRepository.deleteImageById(id);
        inventoryRepository.findByImageId(id).forEach(
                item -> {
                    item.setImageId(null);
                    inventoryRepository.save(item);
                });
        return true;
    }

    public boolean deleteImageByName(String filename) {
        inventoryRepository.deleteImageByName(filename);
        return true;
    }

    public boolean updateMetadataById(String id, Item newMetadata) {
        inventoryRepository.save(newMetadata);
        return true;
    }

    public InputStream findImageStreamById(String id) {
        return inventoryRepository.getResourceById(id);
    }

    public BufferedImage findImageByName(String filename) {
        return inventoryRepository.getImageByName(filename);
    }

    public List<Item> findItemsByString(String stringMatch) {
        return inventoryRepository.findItemsByStringMatch(stringMatch);
    }

    private String getExtensionFromContentType(String contentType) {
        if (contentType == null) {
            return ".png"; // Default
        }
        switch (contentType) {
            case "image/jpeg":
                return ".jpg";
            case "image/png":
                return ".png";
            case "image/gif":
                return ".gif";
            default:
                return ".png";
        }
    }

    // get name from id in Image
    public String getNameByImageId(String id) {
        return inventoryRepository.getNameByImageId(id);
    }

    public String addItem(Item item) {
        Item created_item = inventoryRepository.save(item);
        return created_item.getId();
    }

    public void deleteItemById(String id) {

        Optional<Item> item = inventoryRepository.findById(id);
        if (item.isPresent()) {
            inventoryRepository.deleteImageById(item.get().getImageId());
        }
        inventoryRepository.deleteById(id);
    }

    public List<Item> findAllItems() {
        return inventoryRepository.findAll();
    }

    public String updateItem(Item item) {
        Optional<Item> item_related = inventoryRepository.findById(item.getId());
        if (item_related.isEmpty()) {
            throw new RepositoryInventoryException("Item doesn't exist.");
        }
        Item updated_item = inventoryRepository.save(item);
        return updated_item.getId();
    }

    public Item findItemById(String id) {
        Optional<Item> item = inventoryRepository.findById(id);
        if (item.isPresent()) {
            return item.get();
        }
        throw new RepositoryInventoryException("Item doesn't exist.");
    }
}
