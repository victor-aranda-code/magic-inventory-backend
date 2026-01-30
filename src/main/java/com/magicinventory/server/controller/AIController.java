package com.magicinventory.server.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.dto.ItemDTO;
import com.magicinventory.server.service.AIService;

@RestController
@RequestMapping("/api/v1/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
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

}
