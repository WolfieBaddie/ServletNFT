package com.t2404e.nftservlet.repository.builder;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Enterprise-grade QueryBuilder with debug logging.
 */
public final class QueryBuilder {

    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("^[a-zA-Z0-9_\\.]+$");
    private static final Pattern SAFE_ORDER_BY = Pattern.compile("^[a-zA-Z0-9_\\s,\\.]+$");

    private final String tableName;
    private final List<String> conditions = new ArrayList<>();
    private final List<Object> params = new ArrayList<>();
    private final List<String> joins = new ArrayList<>();
    private String orderBy;
    private Integer limit;
    private Integer offset;

    private boolean debug = false; // bật/tắt debug mode

    private QueryBuilder(String tableName) {
        this.tableName = tableName;
    }

    public static QueryBuilder create(String tableName) {
        Objects.requireNonNull(tableName, "Table name cannot be null");
        return new QueryBuilder(tableName);
    }

    /* ====== Debug mode ====== */

    /** Bật log debug khi build / bind */
    public QueryBuilder debug() {
        this.debug = true;
        return this;
    }

    private void log(String msg) {
        if (debug) System.out.println("[QueryBuilder] " + msg);
    }

    /* ====== Condition builders ====== */

    public QueryBuilder eq(String column, Object value) {
        return appendCondition(column, "=", value);
    }

    public QueryBuilder ne(String column, Object value) {
        return appendCondition(column, "<>", value);
    }

    public QueryBuilder gt(String column, Object value) {
        return appendCondition(column, ">", value);
    }

    public QueryBuilder lt(String column, Object value) {
        return appendCondition(column, "<", value);
    }

    public QueryBuilder like(String column, Object value) {
        return appendCondition(column, "LIKE", value);
    }

    public QueryBuilder join(String joinClause) {
        joins.add(joinClause);
        return this;
    }

    public QueryBuilder between(String column, Object start, Object end) {
        if (start != null && end != null) {
            addCondition(column + " BETWEEN ? AND ?", List.of(start, end));
        }
        return this;
    }

    public QueryBuilder isNull(String column) {
        validateColumn(column);
        conditions.add(column + " IS NULL");
        return this;
    }

    public QueryBuilder isNotNull(String column) {
        validateColumn(column);
        conditions.add(column + " IS NOT NULL");
        return this;
    }

    public QueryBuilder orGroup(ConditionGroup group) {
        QueryBuilder nested = new QueryBuilder(tableName);
        group.apply(nested);
        if (!nested.conditions.isEmpty()) {
            conditions.add("(" + String.join(" OR ", nested.conditions) + ")");
            params.addAll(nested.params);
        }
        return this;
    }

    private QueryBuilder appendCondition(String column, String operator, Object value) {
        if (value == null) return this;
        validateColumn(column);
        addCondition(column + " " + operator + " ?", List.of(value));
        return this;
    }

    private void addCondition(String sqlPart, Collection<?> values) {
        conditions.add(sqlPart);
        params.addAll(values);
    }

    /* ====== WHERE helpers (raw condition) ====== */

    /** WHERE với điều kiện thuần (không tham số) */
    public QueryBuilder where(String condition) {
        if (condition == null || condition.isBlank()) return this;
        conditions.add(condition.trim());
        return this;
    }

    /** WHERE với điều kiện có placeholder '?' và tham số tương ứng */
    public QueryBuilder where(String condition, Object... values) {
        if (condition == null || condition.isBlank()) return this;
        condition = condition.trim();

        // Đếm số lượng '?' để tránh lệch tham số
        long phCount = condition.chars().filter(ch -> ch == '?').count();
        long valCount = values == null ? 0 : values.length;
        if (phCount != valCount) {
            throw new IllegalArgumentException(
                    "Placeholder count (" + phCount + ") != values length (" + valCount + ") for condition: " + condition
            );
        }

        conditions.add(condition);
        if (values != null) Collections.addAll(params, values);
        return this;
    }

    /** alias cho where(...) để code dễ đọc khi nối thêm điều kiện */
    public QueryBuilder andWhere(String condition, Object... values) {
        return where(condition, values);
    }

    /* ====== SQL clauses ====== */

    public QueryBuilder orderBy(String expression) {
        if (expression == null || expression.isBlank()) return this;
        if (!SAFE_ORDER_BY.matcher(expression).matches())
            throw new IllegalArgumentException("Unsafe ORDER BY expression: " + expression);
        this.orderBy = expression;
        return this;
    }

    public QueryBuilder limit(int limit) {
        this.limit = limit;
        return this;
    }

    public QueryBuilder offset(int offset) {
        this.offset = offset;
        return this;
    }

    /* ====== Build & bind ====== */

    public String buildSelect(String... columns) {
        String cols = (columns == null || columns.length == 0)
                ? "*"
                : String.join(", ", columns);

        StringBuilder sql = new StringBuilder("SELECT ").append(cols)
                .append(" FROM ").append(tableName);

        if (!joins.isEmpty())
            sql.append(" ").append(String.join(" ", joins));

        if (!conditions.isEmpty())
            sql.append(" WHERE ").append(String.join(" AND ", conditions));

        if (orderBy != null)
            sql.append(" ORDER BY ").append(orderBy);

        if (limit != null)
            sql.append(" LIMIT ").append(limit);

        if (offset != null)
            sql.append(" OFFSET ").append(offset);

        String builtSql = sql.toString();

        if (debug) {
            log("Built SQL: " + builtSql);
            log("Params: " + params);
        }

        return builtSql;
    }

    public void bindParams(PreparedStatement ps) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object value = params.get(i);
            if (value instanceof Enum<?>) value = ((Enum<?>) value).name();
            ps.setObject(i + 1, value);
        }
        if (debug) log("Bound parameters -> " + params);
    }

    public List<Object> params() {
        return Collections.unmodifiableList(params);
    }

    /* ====== Internal utilities ====== */

    private void validateColumn(String column) {
        //Cho phép alias như a.id, r.name
        if (!SAFE_IDENTIFIER.matcher(column).matches())
            throw new IllegalArgumentException("Invalid column: " + column);
    }

    @FunctionalInterface
    public interface ConditionGroup {
        void apply(QueryBuilder group);
    }
}
