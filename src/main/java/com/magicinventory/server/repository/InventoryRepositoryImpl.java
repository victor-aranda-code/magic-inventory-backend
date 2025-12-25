package com.magicinventory.server.repository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.stereotype.Repository;

import com.magicinventory.server.exception.RepositoryInventoryException;
import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import com.mongodb.client.gridfs.model.GridFSFile;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.IOException;
import java.util.Map;
import java.util.List;

import javax.imageio.ImageIO;

@Repository
public class InventoryRepositoryImpl implements InventoryRepositoryCustom {

    private final GridFsTemplate gridFsTemplate;

    private final MongoTemplate mongoTemplate;

    public InventoryRepositoryImpl(GridFsTemplate gridFsTemplate, MongoTemplate mongoTemplate) {
        this.gridFsTemplate = gridFsTemplate;
        this.mongoTemplate = mongoTemplate;
    }
    @Override
    public String addImage(InputStream content, String filename, Map<String, Object> additionalData) {
        DBObject metaData = new BasicDBObject();
        metaData.putAll(additionalData);

        return gridFsTemplate.store(content, filename, metaData).toString();
    }

    @Override
    public BufferedImage getImageByName(String name) {
        GridFSFile file = gridFsTemplate.findOne(new Query(Criteria.where("filename").is(name)));
        if (file == null) {
            throw new RepositoryInventoryException("Image doesn't exist.");
        }
        try {
            GridFsResource resource = gridFsTemplate.getResource(file);
            return ImageIO.read(resource.getInputStream());
        } catch (IOException e) {            
            throw new RepositoryInventoryException("Error while processing image.");
        }
    }

    @Override
    public void deleteImageById(String id) {
        gridFsTemplate.delete(new Query(Criteria.where("_id").is(id)));
    }

    @Override
    public void deleteImageByName(String name) {
        gridFsTemplate.delete(new Query(Criteria.where("filename").is(name)));
    }

    @Override
    public InputStream getResourceById(String id) {
        GridFSFile file = gridFsTemplate.findOne(new Query(Criteria.where("_id").is(id)));
        if (file == null) {
            throw new RepositoryInventoryException("Image doesn't exist.");
        }
        try {
            return gridFsTemplate.getResource(file).getInputStream();
        } catch (IllegalStateException | IOException e) {
            throw new RepositoryInventoryException("Error while processing image.");
        }
    }

    @Override
    public String getNameByImageId(String id) {
        GridFSFile file = gridFsTemplate.findOne(new Query(Criteria.where("_id").is(id)));
        if (file == null) {
            throw new RepositoryInventoryException("Image doesn't exist.");
        }
        return file.getFilename();
    }

    @Override
    public List<com.magicinventory.server.model.Item> findItemsByStringMatch(String match) {
        String regex = ".*" + match + ".*";

        org.springframework.data.mongodb.core.aggregation.Aggregation aggregation = org.springframework.data.mongodb.core.aggregation.Aggregation
                .newAggregation(
                        org.springframework.data.mongodb.core.aggregation.Aggregation.addFields()
                                .addField("additionalDataPairs").withValue(
                                        new org.bson.Document("$objectToArray", "$additionalData"))
                                .build(),
                        org.springframework.data.mongodb.core.aggregation.Aggregation.match(
                                new Criteria().orOperator(
                                        Criteria.where("name").regex(regex, "i"),
                                        Criteria.where("description").regex(regex, "i"),
                                        Criteria.where("category").regex(regex, "i"),
                                        Criteria.where("location").regex(regex, "i"),
                                        Criteria.where("additionalDataPairs.v").regex(regex, "i"))));

        return mongoTemplate.aggregate(aggregation, "item", com.magicinventory.server.model.Item.class)
                .getMappedResults();
    }
}
