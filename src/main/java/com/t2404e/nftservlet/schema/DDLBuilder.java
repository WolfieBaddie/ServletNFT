package com.t2404e.nftservlet.schema;

import com.t2404e.nftservlet.annotation.*;
import com.t2404e.nftservlet.repository.metadata.EntityMetadata;

import java.lang.reflect.Field;

/**
 * DDLBuilder — Sinh câu lệnh CREATE TABLE hiện đại, rõ ràng.
 *
 * - Không execute DB, chỉ build string.
 * - Tự xử lý dấu phẩy và newline formatting.
 */
public final class DDLBuilder {

    private DDLBuilder() {}

    public static String buildCreateTable(EntityMetadata meta) {
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE ").append(meta.tableName()).append(" (\n");

        for (Field field : meta.allFields()) {
            Column col = field.getAnnotation(Column.class);
            if (col == null) continue;

            String colName = col.name();
            String colType = col.type();
            boolean isId = field.isAnnotationPresent(Id.class);
            Id idAnn = field.getAnnotation(Id.class);

            sb.append("  ").append(colName).append(" ").append(colType);

            if (isId) {
                sb.append(" PRIMARY KEY");
                if (idAnn.autoIncrement()) {
                    sb.append(" AUTO_INCREMENT");
                }
            }

            sb.append(",\n");
        }

        // Xóa dấu phẩy cuối
        int lastComma = sb.lastIndexOf(",");
        if (lastComma != -1) {
            sb.deleteCharAt(lastComma);
        }

        sb.append(");");
        return sb.toString();
    }
}
