package com.magicinventory.server.repository;

import java.io.InputStream;
import java.util.Map;
import java.util.List;
import java.awt.image.BufferedImage;

public interface InventoryRepositoryCustom {

    String addImage(InputStream content, String filename, Map<String, Object> metaData);

    // get by name
    BufferedImage getImageByName(String name);

    // delete by id
    void deleteImageById(String id);

    // delete by name
    void deleteImageByName(String name);

    InputStream getResourceById(String id);

    org.springframework.web.multipart.MultipartFile getMultipartFileById(String id);

    String getNameByImageId(String id);

    List<com.magicinventory.server.model.Item> findItemsByStringMatch(String userId, String match);

    List<com.magicinventory.server.model.Item> findSimilarItems(String userId, java.util.List<Double> embedding);

}
