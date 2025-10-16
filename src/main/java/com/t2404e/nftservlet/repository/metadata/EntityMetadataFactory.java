package com.t2404e.nftservlet.repository.metadata;

import com.t2404e.nftservlet.annotation.Column;
import com.t2404e.nftservlet.annotation.Id;
import com.t2404e.nftservlet.annotation.Table;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public final class EntityMetadataFactory {
    private EntityMetadataFactory() {}

    public static EntityMetadata from(Class<?> clazz) {
        Table table = clazz.getAnnotation(Table.class);
        if (table == null) throw new IllegalArgumentException("@Table missing on " + clazz.getName());

        String tableName = table.name();
        Field idField = null;
        String idColumn = null;
        List<Field> insertable = new ArrayList<>();
        List<Field> updatable = new ArrayList<>();

        for (Field f : clazz.getDeclaredFields()) {
            f.setAccessible(true);

            if (f.isAnnotationPresent(Id.class)) {
                idField = f;
                Column col = f.getAnnotation(Column.class);
                idColumn = (col != null && !col.name().isBlank()) ? col.name() : f.getName();
                continue;
            }

            if (f.isAnnotationPresent(Column.class)) {
                Column c = f.getAnnotation(Column.class);
                if (!c.insertable()) continue;
                insertable.add(f);
                if (c.updatable()) updatable.add(f);
            } else {
                insertable.add(f);
                updatable.add(f);
            }
        }

        if (idField == null) throw new IllegalArgumentException("Missing @Id in " + clazz.getName());
        return new EntityMetadata(tableName, idField, idColumn, insertable, updatable);
    }
}
