package com.t2404e.nftservlet.repository.cache;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import com.t2404e.nftservlet.annotation.*;
import com.t2404e.nftservlet.repository.metadata.EntityMetadata;
import com.t2404e.nftservlet.repository.metadata.EntityMetadataFactory;

public class MetadataCache {
    private static final Map<Class<?>, EntityMetadata> CACHE = new ConcurrentHashMap<>();
    private static final Logger log = Logger.getLogger(MetadataCache.class.getName());

    public static <T> EntityMetadata getMetadata(Class<T> clazz) {
        return CACHE.computeIfAbsent(clazz, EntityMetadataFactory::from);
    }

    public static <T> EntityMetadata buildMetadata(Class<T> clazz) {
        if (!clazz.isAnnotationPresent(Table.class))
            throw new IllegalArgumentException(clazz + " thiếu @Table");

        String tableName = clazz.getAnnotation(Table.class).name();
        Field idField = null;
        String idColumn = null;
        List<Field> insertable = new ArrayList<>();
        List<Field> updatable = new ArrayList<>();

        for (Field f : clazz.getDeclaredFields()) {
            if (!f.isAnnotationPresent(Column.class)) continue;
            f.setAccessible(true);
            Column col = f.getAnnotation(Column.class);

            if (f.isAnnotationPresent(Id.class)) {
                idField = f;
                idColumn = col.name();
                if (!f.getAnnotation(Id.class).autoIncrement()) insertable.add(f);
            } else {
                insertable.add(f);
                updatable.add(f);
            }
        }

        if (idField == null) throw new RuntimeException(clazz + " thiếu @Id");
        log.info(() -> "Cached entity metadata: " + clazz.getSimpleName());

        return new EntityMetadata(tableName, idField, idColumn,
                List.copyOf(insertable), List.copyOf(updatable));
    }
}
