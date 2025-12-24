package com.magicinventory.server.repository;

import com.magicinventory.server.model.Item;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryRepository extends MongoRepository<Item, String>, InventoryRepositoryCustom {

    List<Item> findByName(String name);

    List<Item> findByDatetime(LocalDate datetime);

    List<Item> findByImageId(String imageId);

    // find Items that match a string in any of their properties
   /* @Query("{$or: [" +
            "{'name': {$regex: ?0, $options: 'i'}}, " +
            "{'description': {$regex: ?0, $options: 'i'}}, " +
            "{'category': {$regex: ?0, $options: 'i'}}, " +
            "{'location': {$regex: ?0, $options: 'i'}}" +
            "]}")*/
    @Query("{$text: {$search: ?0}}")
    List<Item> findByNameContaining(String matchString);

    String getNameByImageId(String id);


}
