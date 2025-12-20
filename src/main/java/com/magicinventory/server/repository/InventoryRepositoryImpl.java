package com.magicinventory.server.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Repository;

import java.io.InputStream;

@Repository
public class InventoryRepositoryImpl implements InventoryRepositoryCustom {

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Override
    public String storeImage(InputStream content, String filename) {
        return gridFsTemplate.store(content, filename).toString();
    }
}
