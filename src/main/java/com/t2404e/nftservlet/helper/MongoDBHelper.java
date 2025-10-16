package com.t2404e.nftservlet.helper;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

/**
 * MongoDBHelper — Singleton dùng để quản lý kết nối MongoDB cho toàn hệ thống.
 *
 */
public final class MongoDBHelper {
    private static final String URI = "mongodb://localhost:27017/";
    private static final String DB_NAME = "audit_log";

    private static MongoClient mongoClient;
    private static MongoDatabase db;
    private static boolean CONNECTED = false;

    // Static block — chạy 1 lần khi class được load
    static {
        try {
            ConnectionString connString = new ConnectionString(URI + DB_NAME);
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(connString)
                    .build();

            mongoClient = MongoClients.create(settings);
            db = mongoClient.getDatabase(DB_NAME);

            // Kiểm tra kết nối
            db.runCommand(new Document("ping", 1));
            CONNECTED = true;
            System.out.println("Kết nối thành cng với database " + DB_NAME);

        } catch (MongoException ex) {
            System.err.println("Kết nối thất bại" + ex.getMessage());
        }
    }

    private MongoDBHelper() {
        // Ngăn khởi tạo instance
    }

    /**
     * Trả về MongoDatabase (sử dụng trong repository)
     */
    public static MongoDatabase getDatabase() {
        if (!CONNECTED || db == null) {
            throw new IllegalStateException("Không thể kết nối");
        }
        return db;
    }

    /**
     * Trạng thái kết nối hiện tại
     */
    public static boolean isConnected() {
        return CONNECTED;
    }

    /**
     * Đóng kết nối (gọi khi ứng dụng tắt)
     */
    public static void close() {
        if (mongoClient != null) {
            mongoClient.close();
            CONNECTED = false;
            System.out.println("Đóng kết nối mongodb");
        }
    }
}
