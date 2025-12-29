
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

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.exception.RepositoryInventoryException;
import com.magicinventory.server.model.Item;
import com.magicinventory.server.repository.InventoryRepository;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final Path rootLocation = Paths.get("uploads");

    
    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }
    
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RepositoryInventoryException("Could not initialize storage", e);
        }
    }

    public String addImage(String itemId, MultipartFile image) throws IOException {
        if (image.isEmpty()) {
            throw new IOException("Failed to store empty file.");
        }

        Optional<Item> itemRelated = inventoryRepository.findById(itemId);
        if (itemRelated.isEmpty()) {
            throw new IOException("Item doesn't exist.");
        }
        // Generate unique filename
        String extension = getExtensionFromContentType(image.getContentType());
        String filename = UUID.randomUUID().toString() + extension;

        // metadata
        Map<String, Object> additionalData = new HashMap<>();
        additionalData.put("contentType", image.getContentType());

        String imageId = inventoryRepository.addImage(image.getInputStream(), filename, additionalData);

        Item item = itemRelated.get();
        item.setImageId(imageId);
        inventoryRepository.save(item);

        return imageId;
    }

    public String addMetadata(Item metadata) {
        Item updatedMetadata = inventoryRepository.save(metadata);
        return updatedMetadata.getId();
    }

    public String deleteImageById(String id) {
        List<Item> itemWithImageId = inventoryRepository.findByImageId(id);
        if (itemWithImageId.size() == 0) {
            throw new RepositoryInventoryException("Image doesn't exist");
        }
        inventoryRepository.deleteImageById(id);
        itemWithImageId.forEach(
                item -> {
                    item.setImageId(null);
                    inventoryRepository.save(item);
                });
        return id;
    }

    public String deleteImageByName(String filename) {
        inventoryRepository.deleteImageByName(filename);
        return filename;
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

    public Item addItem(Item item) {
        Item createdItem = inventoryRepository.save(item);
        return createdItem;
    }

    public String deleteItemById(String id) {

        Optional<Item> item = inventoryRepository.findById(id);
        if (item.isPresent()) {
            inventoryRepository.deleteImageById(item.get().getImageId());
        }
        inventoryRepository.deleteById(id);
        return item.get().getId();
    }

    public List<Item> findAllItems() {
        return inventoryRepository.findAll();
    }

    public Item updateItem(Item item) {
        Optional<Item> itemRelated = inventoryRepository.findById(item.getId());
        if (itemRelated.isEmpty()) {
            throw new RepositoryInventoryException("Item doesn't exist.");
        }
        Item updatedItem = inventoryRepository.save(item);
        return updatedItem;
    }

    public Item findItemById(String id) {
        Optional<Item> item = inventoryRepository.findById(id);
        if (item.isPresent()) {
            return item.get();
        }
        throw new RepositoryInventoryException("Item doesn't exist.");
    }
}
