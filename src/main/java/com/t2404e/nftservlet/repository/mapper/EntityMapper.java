package com.t2404e.nftservlet.repository.mapper;

import com.t2404e.nftservlet.repository.metadata.EntityMetadata;
import com.t2404e.nftservlet.annotation.Column;

import java.lang.reflect.*;
import java.sql.ResultSet;

public class EntityMapper {

    public static <T> T fromResultSet(ResultSet rs, Class<T> clazz, EntityMetadata meta) {
        try {
            Constructor<T> ctor = clazz.getDeclaredConstructor();
            ctor.setAccessible(true);
            T entity = ctor.newInstance();

            for (Field f : meta.allFields()) {
                Column colAnn = f.getAnnotation(Column.class);
                if (colAnn == null) continue;

                f.setAccessible(true);
                String col = colAnn.name();

                try {
                    Object value = rs.getObject(col);

                    System.out.printf("[Mapper] Mapping field: %-20s | column: %-20s | value: %s%n",
                            f.getName(), col, value);

                    if (value != null) {
                        if (value instanceof Boolean && (f.getType() == int.class || f.getType() == Integer.class)) {
                            value = ((Boolean) value) ? 1 : 0;
                        }
                        else if (value instanceof java.math.BigInteger && f.getType() == long.class) {
                            value = ((java.math.BigInteger) value).longValue();
                        } else if (value instanceof java.math.BigInteger && f.getType() == Long.class) {
                            value = ((java.math.BigInteger) value).longValue();
                        }
                        else if (value instanceof java.sql.Timestamp && f.getType() == java.time.LocalDateTime.class) {
                            value = ((java.sql.Timestamp) value).toLocalDateTime();
                        }

                        f.set(entity, value);
                    }

                } catch (Exception inner) {
                    System.err.printf("[Mapper][ERROR] Field '%s' <-> Column '%s' | Type: %s | Lỗi: %s%n",
                            f.getName(), col, f.getType().getSimpleName(), inner.getMessage());
                    inner.printStackTrace();
                }
            }

            return entity;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Mapping thất bại cho " + clazz.getSimpleName(), e);
        }
    }
}
