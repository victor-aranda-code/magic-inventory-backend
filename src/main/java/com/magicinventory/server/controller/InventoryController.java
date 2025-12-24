package com.magicinventory.server.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.dto.ItemDTO;
import com.magicinventory.server.exception.RepositoryInventoryException;
import com.magicinventory.server.model.Item;
import com.magicinventory.server.service.InventoryService;

import org.springframework.http.MediaType;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    
    @GetMapping("/hello")
    public String getMethodName(@RequestParam String param) {
        return "Hola " + param;
    }

    // add Item
    @PostMapping("/item")
    public ResponseEntity<String> addItem(@RequestBody ItemDTO itemDTO) {
        try {
            // Save the file to the directory and get the generated filename
            Item item = new Item(itemDTO);
            String filename = inventoryService.addItem(item);
            return ResponseEntity.ok("Item added successfully: " + filename);
        } catch (RepositoryInventoryException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error adding item: " + e.getMessage());
        }
    }

    @PostMapping("/image")
    public ResponseEntity<String> uploadImage(@RequestParam String itemId,
            @RequestParam("image") MultipartFile image) {
        try {
            // Save the file to the directory and get the generated filename
            String filename = inventoryService.addImage(itemId, image);
            return ResponseEntity.ok("Image uploaded successfully: " + filename);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error uploading image: " + e.getMessage());
        }
    }

    // add Item
    @PutMapping("/item")
    public ResponseEntity<String> updateItem(@RequestBody ItemDTO itemDTO) {
        try {
            // Save the file to the directory and get the generated filename
            Item item = new Item(itemDTO);
            String filename = inventoryService.updateItem(item);
            return ResponseEntity.ok("Item updated successfully: " + filename);
        } catch (RepositoryInventoryException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error updating item: " + e.getMessage());
        }
    }

    @GetMapping("/item")
    public ResponseEntity<List<Item>> findItemsByString(@RequestParam String match) {
        try {
            List<Item> items = inventoryService.findItemsByString(match);
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }    
    
    @GetMapping("/item/{id}")
    public ResponseEntity<Item> findItemsById(@PathVariable String id) {
        try {
            Item item = inventoryService.findItemById(id);
            return ResponseEntity.ok(item);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    // find image by id
    @GetMapping("/image/{id}")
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
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    // Delete image
    @DeleteMapping("/image/{id}")
    public ResponseEntity<String> deleteImage(@PathVariable String id) {
        try {
            inventoryService.deleteImageById(id);
            return ResponseEntity.ok("Image deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting image: " + e.getMessage());
        }
    }

    // Delete image
    @DeleteMapping("/item/{id}")
    public ResponseEntity<String> deleteItem(@PathVariable String id) {
        try {
            inventoryService.deleteItemById(id);
            return ResponseEntity.ok("Item deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting item: " + e.getMessage());
        }
    }

    // find all items
    @GetMapping("/item/all")
    public ResponseEntity<List<Item>> findAllItems() {
        try {
            List<Item> items = inventoryService.findAllItems();
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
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