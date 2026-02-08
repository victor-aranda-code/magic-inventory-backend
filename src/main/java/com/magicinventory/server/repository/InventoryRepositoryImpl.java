package com.magicinventory.server.repository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import com.magicinventory.server.exception.RepositoryInventoryException;
import com.magicinventory.server.utils.CustomMultipartFile;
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

    private static final double SEARCH_MATCH_SCORE = 0.9;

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
        try {

            return gridFsTemplate.getResource(file).getInputStream();
        } catch (IllegalStateException | IOException e) {
            throw new RepositoryInventoryException("Error while processing image.");
        }
    }

    @Override
    public MultipartFile getMultipartFileById(String id) {
        GridFSFile file = gridFsTemplate.findOne(new Query(Criteria.where("_id").is(id)));
        if (file == null) {
            return null;
        }
        try {
            GridFsResource resource = gridFsTemplate.getResource(file);
            byte[] content = resource.getInputStream().readAllBytes();
            String contentType = file.getMetadata() != null ? file.getMetadata().getString("contentType")
                    : "image/png";
            return new CustomMultipartFile(content, file.getFilename(), file.getFilename(), contentType);
        } catch (IOException e) {
            throw new RepositoryInventoryException("Error while processing image.");
        }
    }

    @Override
    public String getNameByImageId(String id) {
        GridFSFile file = gridFsTemplate.findOne(new Query(Criteria.where("_id").is(id)));
        return file.getFilename();
    }

    @Override
    public List<com.magicinventory.server.model.Item> findItemsByStringMatch(String userId, String match) {
        String regex = ".*" + match + ".*";

        org.springframework.data.mongodb.core.aggregation.Aggregation aggregation = org.springframework.data.mongodb.core.aggregation.Aggregation
                .newAggregation(
                        org.springframework.data.mongodb.core.aggregation.Aggregation.addFields()
                                .addField("additionalDataPairs").withValue(
                                        new org.bson.Document("$objectToArray", "$additionalData"))
                                .build(),
                        org.springframework.data.mongodb.core.aggregation.Aggregation.match(
                                new Criteria()
                                        .orOperator(
                                                Criteria.where("name").regex(regex, "i"),
                                                Criteria.where("description").regex(regex, "i"),
                                                Criteria.where("category").regex(regex, "i"),
                                                Criteria.where("location").regex(regex, "i"),
                                                Criteria.where("additionalDataPairs.v").regex(regex, "i"))
                                        .andOperator(
                                                Criteria.where("userId").regex(userId, "i"))));

        return mongoTemplate.aggregate(aggregation, "item", com.magicinventory.server.model.Item.class)
                .getMappedResults();
    }

    @Override
    public List<com.magicinventory.server.model.Item> findSimilarItems(String userId, List<Double> embedding) {
        // Construct the $vectorSearch arguments
        org.bson.Document vectorSearchArgs = new org.bson.Document("index", "embedding")
                .append("path", "embedding")
                .append("queryVector", embedding)
                .append("numCandidates", 200)
                .append("limit", 20); // Get more candidates to filter by score later

        // Add filter to ensure data privacy/multi-tenancy
        if (userId != null) {
            vectorSearchArgs.append("filter", new org.bson.Document("userId", userId));
        }

        // Create the custom aggregation stage for $vectorSearch
        org.springframework.data.mongodb.core.aggregation.AggregationOperation vectorSearchStage = context -> new org.bson.Document(
                "$vectorSearch", vectorSearchArgs);

        // Define the projection to include the similarity score from Atlas metadata
        org.bson.Document projection = new org.bson.Document()
                .append("name", 1)
                .append("category", 1)
                .append("description", 1)
                .append("location", 1)
                .append("imageId", 1)
                .append("userId", 1)
                .append("embedding", 1)
                .append("additionalData", 1)
                .append("score", new org.bson.Document("$meta", "vectorSearchScore"));

        org.springframework.data.mongodb.core.aggregation.AggregationOperation projectStage = context -> new org.bson.Document(
                "$project", projection);

        // Build the aggregation pipeline including a threshold filter
        // A threshold of 0.6 is a good balance for "similar" results
        org.springframework.data.mongodb.core.aggregation.Aggregation aggregation = org.springframework.data.mongodb.core.aggregation.Aggregation
                .newAggregation(
                        vectorSearchStage,
                        projectStage,
                        org.springframework.data.mongodb.core.aggregation.Aggregation.match(
                                org.springframework.data.mongodb.core.query.Criteria.where("score")
                                        .gte(SEARCH_MATCH_SCORE)));

        // Execute the aggregation and map results to Item class
        return mongoTemplate.aggregate(aggregation, "item", com.magicinventory.server.model.Item.class)
                .getMappedResults();
    }
}
