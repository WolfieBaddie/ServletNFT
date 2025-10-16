package com.t2404e.nftservlet.repository;

import com.t2404e.nftservlet.repository.builder.SqlBuilder;
import com.t2404e.nftservlet.repository.mapper.EntityMapper;
import com.t2404e.nftservlet.repository.metadata.EntityMetadata;
import com.t2404e.nftservlet.repository.cache.MetadataCache;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.*;

public class BaseRepository<T> {
    private final Connection connection;
    private final Class<T> entityClass;
    private final EntityMetadata meta;

    public BaseRepository(Connection conn, Class<T> clazz) {
        this.connection = conn;
        this.entityClass = clazz;
        this.meta = MetadataCache.getMetadata(clazz);
    }

    public void save(T entity) throws SQLException {
        if(meta.insertable().isEmpty()) throw new IllegalStateException("No insertable field found for: " + meta.tableName());
        String sql = SqlBuilder.buildInsert(meta);

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int index = 1;
            for (Field f : meta.insertable()) {
                f.setAccessible(true);
                Object value = f.get(entity);
                stmt.setObject(index++, value);
            }

            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Insert failed, no rows affected. SQL: " + sql);
            }

            //Nếu ID là AUTO_INCREMENT => cập nhật lại entity sau khi insert
            if (meta.idField() != null) {
                Field idField = meta.idField();
                idField.setAccessible(true);

                var rsKeys = stmt.getGeneratedKeys();
                if (rsKeys.next()) {
                    Object generatedId = rsKeys.getObject(1);
                    // Fix type mismatch BigInteger → long
                    if (generatedId instanceof java.math.BigInteger) {
                        generatedId = ((java.math.BigInteger) generatedId).longValue();
                    }
                    idField.set(entity, generatedId);
                }
                rsKeys.close();
            }

        } catch (IllegalAccessException e) {
            throw new RuntimeException("Reflection access failed in save() for "
                    + meta.tableName() + ": " + e.getMessage(), e);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQLState=" + e.getSQLState());
            System.err.println("ErrorCode=" + e.getErrorCode());
            System.err.println("Message=" + e.getMessage());
            throw new SQLException("SQL error during save() for " + meta.tableName()
                    + ":\n" + sql + "\nCause: " + e.getMessage(), e);
        }
    }



    public void update(T entity) throws SQLException {
        String sql = SqlBuilder.buildUpdate(meta);
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            int i = 1;
            for (Field f : meta.updatable()) stmt.setObject(i++, f.get(entity));
            stmt.setObject(i, meta.idField().get(entity));
            stmt.executeUpdate();
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public T findById(Object id) throws SQLException {
        String sql = "SELECT * FROM " + meta.tableName() + " WHERE " + meta.idColumn() + " = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, id);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? EntityMapper.fromResultSet(rs, entityClass, meta) : null;
        }
    }

    public List<T> findAll() throws SQLException {
        String sql = "SELECT * FROM " + meta.tableName();
        List<T> list = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(EntityMapper.fromResultSet(rs, entityClass, meta));
        }
        return list;
    }

    public void softDelete(Object id) throws SQLException {
        String sql = "UPDATE " + meta.tableName() + " SET is_deleted = 1, updated_at = NOW() WHERE " + meta.idColumn() + " = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, id);
            int affected = stmt.executeUpdate();
            System.out.println("[DEBUG] Soft delete executed: " + affected + " row(s) affected for " + meta.tableName());
        }
    }

    // === CHECK EXISTENCE ===
    public boolean existsById(Object id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + meta.tableName() +
                " WHERE " + meta.idColumn() + " = ? AND (is_deleted = 0 OR is_deleted IS NULL)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

}
