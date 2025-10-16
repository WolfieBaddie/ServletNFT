package com.t2404e.nftservlet.repository.builder;

import java.util.*;
import com.t2404e.nftservlet.repository.metadata.EntityMetadata;

public class SqlBuilder {
    public static String buildInsert(EntityMetadata meta) {

        List<String> cols = meta.insertable().stream()
                .map(meta::resolveColumnName)
                .toList();

        if (cols.isEmpty()) throw new IllegalStateException("No insertable columns for " + meta.tableName());

        String placeholders = String.join(", ", Collections.nCopies(cols.size(), "?"));

        return new StringBuilder("INSERT INTO ")
                .append(meta.tableName())
                .append(" (")
                .append(String.join(", ", cols))
                .append(") VALUES (")
                .append(placeholders)
                .append(")")
                .toString();
    }

    public static String buildUpdate(EntityMetadata meta) {
        if (meta.updatable().isEmpty()) {
            throw new IllegalStateException("No updatable fields for: " + meta.tableName());
        }

        List<String> sets = meta.updatable().stream()
                .map(meta::resolveColumnName)
                .map(c -> c + " = ?")
                .toList();

        return new StringBuilder("UPDATE ")
                .append(meta.tableName())
                .append(" SET ")
                .append(String.join(", ", sets))
                .append(" WHERE ")
                .append(meta.resolveColumnName(meta.idField()))
                .append(" = ?")
                .toString();
    }

    public static String buildSoftDelete(EntityMetadata meta, String flagColumn, String whereClause) {
        StringBuilder sql = new StringBuilder("UPDATE ")
                .append(meta.tableName())
                .append(" SET `")
                .append(flagColumn)
                .append("` = ?");
        if (whereClause != null && !whereClause.isBlank()) {
            sql.append(" WHERE ").append(whereClause);
        }
        return sql.toString();
    }

    public static String buildDeletePhysical(EntityMetadata meta, String whereClause) {
        StringBuilder sql = new StringBuilder("DELETE FROM ")
                .append(meta.tableName());
        if (whereClause != null && !whereClause.isBlank()) {
            sql.append(" WHERE ").append(whereClause);
        }
        return sql.toString();
    }


    public static String buildSelect(EntityMetadata meta, String where, String order, Integer limit, Integer offset) {
        StringBuilder sql = new StringBuilder("SELECT ")
                .append(String.join(", ", meta.selectableColumnNames().stream()
                        .map(c -> "`" + c + "`")
                        .toList()))
                .append(" FROM ")
                .append(meta.tableName());

        if (where != null && !where.isBlank()) sql.append(" WHERE ").append(where);
        if (order != null && !order.isBlank()) sql.append(" ORDER BY ").append(order);
        if (limit != null) sql.append(" LIMIT ").append(limit);
        if (offset != null) sql.append(" OFFSET ").append(offset);

        return sql.toString();
    }
}
