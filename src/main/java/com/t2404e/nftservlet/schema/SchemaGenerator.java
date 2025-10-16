package com.t2404e.nftservlet.schema;

import com.t2404e.nftservlet.annotation.*;
import com.t2404e.nftservlet.repository.cache.MetadataCache;
import com.t2404e.nftservlet.repository.metadata.EntityMetadata;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

/**
 * SchemaGenerator
 * ----------------
 * Tự động generate DDL (DROP + CREATE TABLE) dựa trên @Table và @Column.
 *
 * 🔹 Tư duy thiết kế hiện đại:
 *   - Không trộn build string + execute trong 1 loop.
 *   - Dùng DDLBuilder để sinh SQL.
 *   - Logging thay cho println.
 */
public final class SchemaGenerator {

    private static final Logger log = Logger.getLogger(SchemaGenerator.class.getName());

    private SchemaGenerator() {
        // prevent instantiation
    }

    public static <T> void dropAndCreateTable(Connection conn, Class<T> clazz) throws SQLException {
        EntityMetadata meta = MetadataCache.getMetadata(clazz);
        String tableName = meta.tableName();

        //DROP TABLE
        executeSql(conn, "DROP TABLE IF EXISTS " + tableName);
        log.info(() -> "Dropped table if existed: " + tableName);

        //CREATE TABLE
        String createSql = DDLBuilder.buildCreateTable(meta);
        executeSql(conn, createSql);
        log.info(() -> "Created table: " + tableName + "\n📜 SQL:\n" + createSql);
    }

    private static void executeSql(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new SQLException("chemaGenerator failed executing SQL:\n" + sql, e);
        }
    }
}
