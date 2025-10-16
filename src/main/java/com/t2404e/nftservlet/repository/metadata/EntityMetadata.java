package com.t2404e.nftservlet.repository.metadata;

import com.t2404e.nftservlet.annotation.Column;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public record EntityMetadata(
        String tableName,
        Field idField,
        String idColumn,
        List<Field> insertable,
        List<Field> updatable
)
{
    public List<Field> allFields()
    {
        var all = new ArrayList<>(insertable);
        if(!all.contains(tableName)) all.add(idField);
        return all;
    }

    public String columnName(Field f)
    {
        Column c = f.getAnnotation(Column.class);
        return (c != null && !c.name().isBlank()) ? c.name() : f.getName();
    }

    public List<String> selectableColumnNames() {
        List<String> cols = new ArrayList<>();
        cols.add(idColumn);
        for (Field f : insertable) {
            cols.add(resolveColumnName(f));
        }
        return cols;
    }

    public String resolveColumnName(Field f) {
        var colAnn = f.getAnnotation(Column.class);
        String name = (colAnn != null && !colAnn.name().isBlank()) ? colAnn.name() : f.getName();
        return "`" + name + "`";
    }
}
