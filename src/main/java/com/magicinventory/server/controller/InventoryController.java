package com.magicinventory.server.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.dto.ItemDTO;
import com.magicinventory.server.exception.RepositoryInventoryException;
import com.magicinventory.server.model.Item;
import com.magicinventory.server.model.User;
import com.magicinventory.server.service.InventoryService;

import org.springframework.http.MediaType;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // add Item
    @PostMapping("/items")
    public ResponseEntity<Item> addItem(@AuthenticationPrincipal User user, @RequestBody ItemDTO itemDTO) {
        try {
            // Save the file to the directory and get the generated filename
            if (itemDTO == null || itemDTO.getName() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }

            itemDTO.setUserId(user.getId());
            Item item = new Item(itemDTO);
            Item createdItem = inventoryService.addItem(item);
            return ResponseEntity.ok(createdItem);
        } catch (RepositoryInventoryException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @PostMapping("/images")
    public ResponseEntity<Item> uploadImage(@AuthenticationPrincipal User user, @RequestParam String itemId,
            @RequestParam("image") MultipartFile image) {
        try {
            if (itemId == null || image == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }
            // Save the file to the directory and get the generated filename
            String imageId = inventoryService.addImage(itemId, image);
            if (imageId == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
            }
            Item item = inventoryService.findItemById(itemId);
            return ResponseEntity.ok(item);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }
    }

    // add Item
    @PutMapping("/items/{id}")
    public ResponseEntity<Item> updateItem(@AuthenticationPrincipal User user, @PathVariable String id,
            @RequestBody ItemDTO itemDTO) {
        try {
            if (itemDTO == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }
            itemDTO.setId(id);
            // Save the file to the directory and get the generated filename
            Item item = new Item(itemDTO);
            Item updatedItem = inventoryService.updateItem(item);
            return ResponseEntity.ok(updatedItem);
        } catch (RepositoryInventoryException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }
    }

    @GetMapping("/items")
    public ResponseEntity<List<Item>> getItems(@AuthenticationPrincipal User user,
            @RequestParam(required = false) String search) {
        try {
            List<Item> items;
            if (search != null && !search.isEmpty()) {
                items = inventoryService.findItemsByString(user.getId(), search);
            } else {
                items = inventoryService.findAllItems(user);
            }
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }
    }

    @PostMapping("/search")
    public ResponseEntity<List<Item>> searchItems(@AuthenticationPrincipal User user,
            @RequestParam(required = false) String query, @RequestParam(required = false) MultipartFile image) {
        try {
            List<Item> items = inventoryService.searchSimilarItems(user, query, image);
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<Item> findItemsById(@PathVariable String id) {
        try {
            Item item = inventoryService.findItemById(id);
            return ResponseEntity.ok(item);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }
    }

    // find image by id
    @GetMapping("/images/{id}")
    public ResponseEntity<InputStreamResource> findImageById(@PathVariable String id) {
        try {
            InputStream resource = inventoryService.findImageStreamById(id);
            if (resource == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            String filename = inventoryService.getNameByImageId(id);
            String contentType = "png";

            if (filename != null && filename.contains(".")) {
                String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
                contentType = getContentTypeFromExtension(extension);
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(new InputStreamResource(resource));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }
    }

    // Delete image
    @DeleteMapping("/images/{id}")
    public ResponseEntity<String> deleteImage(@PathVariable String id) {
        try {
            inventoryService.deleteImageById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }
    }

    // Delete image
    @DeleteMapping("/items/{id}")
    public ResponseEntity<String> deleteItem(@PathVariable String id) {
        try {
            inventoryService.deleteItemById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }
    }

    private String getContentTypeFromExtension(String extension) {
        switch (extension) {
            case "jpg", "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            default:
                return "image/png";
        }
    }
}