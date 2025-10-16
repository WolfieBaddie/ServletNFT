package com.t2404e.nftservlet.repository;

import com.mongodb.client.MongoCollection;
import com.t2404e.nftservlet.entity.AuditLog;
import org.bson.Document;

public interface AuditLogRepository {
    void log(AuditLog auditLog);
    MongoCollection<Document> getAuditCollection();
}
