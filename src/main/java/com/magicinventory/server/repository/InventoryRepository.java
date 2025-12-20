package com.magicinventory.server.repository;

import com.magicinventory.server.model.Item;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface InventoryRepository extends MongoRepository<Item, String>, InventoryRepositoryCustom {

}
