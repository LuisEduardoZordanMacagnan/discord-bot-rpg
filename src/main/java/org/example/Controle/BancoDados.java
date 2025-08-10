package org.example.controle;

import static com.mongodb.client.model.Filters.eq;

import io.github.cdimascio.dotenv.Dotenv;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

public class BancoDados {
    private static MongoClient mongoClient;

    public static MongoClient getInstancia() {
        final Dotenv config = Dotenv.configure().load();
        if (mongoClient == null) {
            mongoClient = MongoClients.create(config.get("MONGO_DB_TOKEN"));
        }
        return mongoClient;
    }
}