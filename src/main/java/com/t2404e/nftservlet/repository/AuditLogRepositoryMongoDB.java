package com.t2404e.nftservlet.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.t2404e.nftservlet.entity.AuditLog;
import com.t2404e.nftservlet.helper.MongoDBHelper;
import org.bson.Document;

import java.time.Instant;
import java.util.Map;

public class AuditLogRepositoryMongoDB implements AuditLogRepository {
    private final MongoCollection<Document> collection;

    public AuditLogRepositoryMongoDB() {
        MongoDatabase db = MongoDBHelper.getDatabase();
        this.collection = db.getCollection("audit_logs");
    }

    @Override
    public void log(AuditLog auditLog) {
        Document logDoc = new Document()
                .append("timestamp", Instant.now().toString())
                .append("user_id", auditLog.getUser_id())
                .append("action", auditLog.getAction())
                .append("operation", auditLog.getOperation())
                .append("target_table", auditLog.getTarget_table())
                .append("target_id", auditLog.getTarget_id())
                .append("ip_address", auditLog.getIp_address())
                .append("user_agent", auditLog.getUser_agent())
                .append("old_data", auditLog.getOld_data())
                .append("new_data", auditLog.getNew_data());

        collection.insertOne(logDoc);
        System.out.println("📘 [AuditLog] Inserted action: " + auditLog.getAction());
    }

    @Override
    public MongoCollection<Document> getAuditCollection() {
        return collection;
    }
}
