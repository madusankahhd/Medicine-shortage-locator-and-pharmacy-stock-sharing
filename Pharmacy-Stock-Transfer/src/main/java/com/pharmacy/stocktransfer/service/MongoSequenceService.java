
package com.pharmacy.stocktransfer.service;

import org.bson.Document;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Service
public class MongoSequenceService {

    private final MongoTemplate mongoTemplate;

    public MongoSequenceService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public Integer generateSequence(String sequenceName) {

        Document counter = mongoTemplate.findAndModify(
                Query.query(where("_id").is(sequenceName)),
                new Update().inc("seq", 1),
                FindAndModifyOptions.options()
                        .returnNew(true)
                        .upsert(true),
                Document.class,
                "database_sequences"
        );

        if (counter == null) {
            throw new RuntimeException(
                    "Could not generate ID for: " + sequenceName
            );
        }

        return counter.getInteger("seq");
    }
}
