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
    /*
     * @Query("{$or: [" +
     * "{'name': {$regex: ?0, $options: 'i'}}, " +
     * "{'description': {$regex: ?0, $options: 'i'}}, " +
     * "{'category': {$regex: ?0, $options: 'i'}}, " +
     * "{'location': {$regex: ?0, $options: 'i'}}" +
     * "]}")
     */
    @Query("{$text: {$search: ?0}}")
    List<Item> findByNameContaining(String matchString);

    String getNameByImageId(String id);

    // Exists imageId with userId
    @Query(value = "{ 'imageId': ?0, 'userId': ?1 }", exists = true)
    boolean existsImageIdWithUserId(String imageId, String userId);

    // Exists imageId
    @Query(value = "{ 'imageId': ?0}", exists = true)
    boolean existsImageId(String imageId);

    // Exists itemId
    @Query(value = "{ 'id': ?0}", exists = true)
    boolean existsItemId(String itemId);

    // Exists itemId with userId
    @Query(value = "{ 'id': ?0, 'userId': ?1 }", exists = true)
    boolean existsItemIdWithUserId(String itemId, String userId);

    @Query("{ 'userId': ?0 }")
    List<Item> findAllByUserId(String userId);

}
