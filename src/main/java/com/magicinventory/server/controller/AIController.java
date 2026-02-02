package com.magicinventory.server.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.dto.ItemDTO;
import com.magicinventory.server.model.Item;
import com.magicinventory.server.model.User;
import com.magicinventory.server.service.AIService;
import com.magicinventory.server.service.InventoryService;

@RestController
@RequestMapping("/api/v1/ai")
public class AIController {

    private final AIService aiService;
    private InventoryService inventoryService;

    public AIController(AIService aiService, InventoryService inventoryService) {
        this.aiService = aiService;
        this.inventoryService = inventoryService;
    }

    @PostMapping("/autocomplete")
    public ResponseEntity<ItemDTO> autocompleteMetadata(@RequestParam("image") MultipartFile image,
            @RequestPart(value = "item", required = false) ItemDTO metadata) {
        if (image == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

        try {
            ItemDTO itemDTO = aiService.autocompleteMetadata(image, metadata);
            return ResponseEntity.ok(itemDTO);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/search")
    public ResponseEntity<List<Item>> searchItems(@AuthenticationPrincipal User user,
            @RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        try {
            List<Item> items = inventoryService.searchSimilarItems(user, query, image);
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

}
