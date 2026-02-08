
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.dto.ItemDTO;
import com.magicinventory.server.exception.RepositoryInventoryException;
import com.magicinventory.server.exception.UserException;
import com.magicinventory.server.model.Item;
import com.magicinventory.server.model.Role;
import com.magicinventory.server.model.User;
import com.magicinventory.server.repository.InventoryRepository;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final AIService aiService;
    private final Path rootLocation = Paths.get("uploads");

    public InventoryService(InventoryRepository inventoryRepository, AIService aiService) {
        this.inventoryRepository = inventoryRepository;
        this.aiService = aiService;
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RepositoryInventoryException("User not authenticated");
        }
        Role role = ((User) authentication.getPrincipal()).getRole();
        if (role == Role.USER) {
            try {
                // Check if related item is of same user as the one updating
                isItemUserSameAsUser(itemId, ((User) authentication.getPrincipal()).getId());
            } catch (UserException e) {
                throw new RepositoryInventoryException("Item doesn't belong to user.");
            }
        }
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

        // Regenerate embedding because image changed (visual context might change)
        updateItemEmbedding(item);

        inventoryRepository.save(item);

        return imageId;
    }

    public String addMetadata(Item metadata) {
        Item updatedMetadata = inventoryRepository.save(metadata);
        return updatedMetadata.getId();
    }

    public String deleteImageById(String imageId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RepositoryInventoryException("User not authenticated");
        }
        Role role = ((User) authentication.getPrincipal()).getRole();
        if ((!inventoryRepository.existsImageIdWithUserId(imageId, ((User) authentication.getPrincipal()).getId())
                && role != Role.ADMIN)
                && (!inventoryRepository.existsImageId(imageId) && role == Role.ADMIN)) {
            throw new RepositoryInventoryException("Image doesn't exist");
        }

        List<Item> itemWithImageId = inventoryRepository.findByImageId(imageId);
        if (itemWithImageId.size() == 0) {
            throw new RepositoryInventoryException("Image doesn't exist");
        }
        inventoryRepository.deleteImageById(imageId);
        itemWithImageId.forEach(
                item -> {
                    item.setImageId(null);
                    updateItemEmbedding(item); // Update embedding as image is gone
                    inventoryRepository.save(item);
                });
        return imageId;
    }

    public String deleteImageByName(String filename) {
        inventoryRepository.deleteImageByName(filename);
        return filename;
    }

    public InputStream findImageStreamById(String imageId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RepositoryInventoryException("User not authenticated");
        }
        if (!inventoryRepository.existsImageIdWithUserId(imageId, ((User) authentication.getPrincipal()).getId())
                && (((User) authentication.getPrincipal()).getRole() == Role.ADMIN
                        && !inventoryRepository.existsImageId(imageId))) {
            throw new RepositoryInventoryException("Image doesn't exist");
        }
        return inventoryRepository.getResourceById(imageId);
    }

    public BufferedImage findImageByName(String filename) {
        return inventoryRepository.getImageByName(filename);
    }

    public List<Item> findItemsByString(String userId, String stringMatch) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RepositoryInventoryException("User not authenticated");
        }
        Role role = ((User) authentication.getPrincipal()).getRole();
        if (role == Role.ADMIN) {
            // Search in any user
            return inventoryRepository.findItemsByStringMatch(".*", stringMatch);
        } else {
            return inventoryRepository.findItemsByStringMatch(userId, stringMatch);
        }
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
        updateItemEmbedding(item);
        Item createdItem = inventoryRepository.save(item);
        return createdItem;
    }

    public String deleteItemById(String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RepositoryInventoryException("User not authenticated");
        }
        Role role = ((User) authentication.getPrincipal()).getRole();
        if ((!inventoryRepository.existsItemIdWithUserId(id, ((User) authentication.getPrincipal()).getId())
                && role != Role.ADMIN)
                && (!inventoryRepository.existsItemId(id) && role == Role.ADMIN)) {
            throw new RepositoryInventoryException("Item doesn't exist");
        }
        Optional<Item> item = inventoryRepository.findById(id);
        if (item.isPresent()) {
            inventoryRepository.deleteImageById(item.get().getImageId());
        }
        inventoryRepository.deleteById(id);
        return item.get().getId();
    }

    public List<Item> findAllItems(User user) {
        if (user.getRole() == Role.ADMIN) {
            return inventoryRepository.findAll();
        }
        if (user.getRole() == Role.USER) {
            return inventoryRepository.findAllByUserId(user.getId());
        }

        throw new UserException("Invalid user role");
    }

    public Item updateItem(Item item) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RepositoryInventoryException("User not authenticated");
        }
        Role role = ((User) authentication.getPrincipal()).getRole();
        if (role == Role.USER) {
            try {
                // Check if related item is of same user as the one updating
                isItemUserSameAsUser(item.getId(),
                        ((User) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getId());
            } catch (UserException e) {
                throw new RepositoryInventoryException("Item doesn't belong to user.");
            }
        }
        Optional<Item> itemRelated = inventoryRepository.findById(item.getId());
        if (itemRelated.isEmpty()) {
            throw new RepositoryInventoryException("Item doesn't exist.");
        }

        updateItemEmbedding(item);

        Item updatedItem = inventoryRepository.save(item);
        return updatedItem;
    }

    public Item findItemById(String id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RepositoryInventoryException("User not authenticated");
        }
        Role role = ((User) authentication.getPrincipal()).getRole();
        if ((!inventoryRepository.existsItemIdWithUserId(id, ((User) authentication.getPrincipal()).getId())
                && role != Role.ADMIN)
                && (!inventoryRepository.existsItemId(id) && role == Role.ADMIN)) {
            throw new RepositoryInventoryException("Item doesn't exist");
        }
        Optional<Item> item = inventoryRepository.findById(id);
        if (item.isPresent()) {
            return item.get();
        }
        throw new RepositoryInventoryException("Item doesn't exist.");
    }

    public void isItemUserSameAsUser(String itemId, String id) {
        Optional<Item> item = inventoryRepository.findById(itemId);
        if (item.isPresent()) {
            if (!item.get().getUserId().equals(id)) {
                throw new UserException("Item doesn't belong to user.");
            }
        }
    }

    private void updateItemEmbedding(Item item) {
        String textToVectorize = (item.getName() != null ? "Name: " + item.getName() + "\n" : "") +
                (item.getDescription() != null ? "Description: " + item.getDescription() + "\n" : "") +
                (item.getCategory() != null ? "Category: " + item.getCategory() : "");
        if (item.getImageId() != null) {
            try {
                MultipartFile imageFile = inventoryRepository.getMultipartFileById(item.getImageId());
                if (imageFile != null) {
                    ItemDTO metadata = aiService.autocompleteMetadata(imageFile, new ItemDTO(item));
                    String imageDesc = (metadata.getName() != null ? "Name: " + metadata.getName() + "\n" : "") +
                            (metadata.getDescription() != null ? "Description: " + metadata.getDescription() + "\n"
                                    : "")
                            +
                            (metadata.getCategory() != null ? "Category: " + metadata.getCategory() : "");
                    textToVectorize += "\nImage Description:\n" + imageDesc;
                }
            } catch (Exception e) {
                System.err.println("Failed to generate image description: " + e.getMessage());
            }
        }
        if (!textToVectorize.trim().isEmpty()) {
            try {
                List<Double> embedding = aiService.generateEmbedding(textToVectorize);
                item.setEmbedding(embedding);
            } catch (Exception e) {
                // Log and continue, or handle as needed. For now, we allow saving without
                // embedding if AI fails
                System.err.println("Failed to generate embedding: " + e.getMessage());
            }
        }
    }

    public List<Item> searchSimilarItems(User user, String query, MultipartFile image) {
        String searchText = query;
        if (image != null && !image.isEmpty()) {
            // Generate description from image
            com.magicinventory.server.dto.ItemDTO metadata = aiService.autocompleteMetadata(image,
                    new com.magicinventory.server.dto.ItemDTO());
            String imageDesc = (metadata.getName() != null ? "Name: " + metadata.getName() + "\n" : "") +
                    (metadata.getDescription() != null ? "Description: " + metadata.getDescription() + "\n" : "") +
                    (metadata.getCategory() != null ? "Category: " + metadata.getCategory() : "");
            if (searchText == null) {
                searchText = "Image Description:\n" + imageDesc;
            } else {
                searchText += "\nImage Description:\n" + imageDesc;
            }
        }

        if (searchText == null || searchText.trim().isEmpty()) {
            return List.of();
        }

        List<Double> embedding = aiService.generateEmbedding(searchText);
        return inventoryRepository.findSimilarItems(user.getId(), embedding);
    }
}
