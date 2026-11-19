package main.java.db.mongodb;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

// owns the shared mongodb client and selected database.
public class MongoConnectionManager {
    private static MongoConnectionManager instance;
    private MongoClient mongoClient;
    private MongoDatabase database;

    private MongoConnectionManager() {
        // create one client so dao instances share the same connection resources.
        mongoClient = MongoClients.create("mongodb://localhost:27017");
        database = mongoClient.getDatabase("student_marks");
    }

    public static MongoConnectionManager getInstance() {
        if (instance == null) {
            instance = new MongoConnectionManager();
        }
        return instance;
    }

    public MongoDatabase getDatabase() {
        return database;
    }
}
