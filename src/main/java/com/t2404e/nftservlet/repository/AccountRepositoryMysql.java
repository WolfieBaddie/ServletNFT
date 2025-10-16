package com.t2404e.nftservlet.repository;

import com.t2404e.nftservlet.MySqlHelper;
import com.t2404e.nftservlet.entity.Account;
import com.t2404e.nftservlet.repository.builder.QueryBuilder;
import com.t2404e.nftservlet.repository.metadata.EntityMetadataFactory;
import com.t2404e.nftservlet.repository.mapper.EntityMapper;

import java.sql.*;
import java.util.*;

/**
 * Repository xử lý CRUD cho entity Account.
 * Hoàn toàn tương thích với SqlBuilder & QueryBuilder tự phát triển.
 */
public class AccountRepositoryMysql extends BaseRepository<Account> {

    private final MySqlHelper helper = new MySqlHelper();
    private final EntityMapper mapper = new EntityMapper();
    private final String tableName;

    public AccountRepositoryMysql(Connection conn) {
        super(conn, Account.class);
        this.tableName = EntityMetadataFactory.from(Account.class).tableName();
    }

    /**
     * Tạo tài khoản mới.
     */
    @Override
    public void save(Account entity) throws SQLException {
        super.save(entity);
    }

    /**
     * Tìm một tài khoản theo username.
     */
    public Optional<Account> findByUsername(String username) {
        QueryBuilder qb = QueryBuilder.create("accounts")
                .eq("username", username)
                .limit(1).debug();

        String sql = qb.buildSelect("*");

        try (Connection conn = helper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            qb.bindParams(ps);

            try (ResultSet rs = ps.executeQuery()) {
                List<Account> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapper.fromResultSet(rs, Account.class, EntityMetadataFactory.from(Account.class)));
                }
                return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi tìm tài khoản theo username: " + username, e);
        }
    }
    public String findPermissionsById(long id) throws SQLException {
        // Xây query builder cho bảng accounts
        String permissions = "";
        QueryBuilder qb = QueryBuilder.create("accounts a")
                .join("JOIN roles r ON a.role_id = r.id")
                .join("JOIN role_permissions rp ON r.id = rp.role_id")
                .eq("a.id", id)
                .debug();

        String sql = qb.buildSelect("r.name");
        System.out.println("[DEBUG][SQL] " + sql);
        System.out.println("[DEBUG][Params] a.id=" + id);


        try (Connection conn = helper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            qb.bindParams(ps);
            System.out.println("[DEBUG] Bound parameters successfully.");

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("[DEBUG] Executing query...");
                int row = 0;
                if (rs.next()) {
                    permissions = rs.getString("name");
                }
            }

        } catch (SQLException e) {
            System.err.println("[ERROR] findPermissionsById failed: " + e.getMessage());
            throw e;
        }

        System.out.println("[DEBUG] Permissions result: " + permissions);
        return permissions;
    }

    /**
     * Lấy toàn bộ tài khoản (phục vụ debug hoặc admin list).
     */
    public List<Account> findAll() {
        QueryBuilder qb = QueryBuilder.create(tableName).orderBy("id DESC");
        String sql = qb.buildSelect("*");

        try (Connection conn = helper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Account> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapper.fromResultSet(rs, Account.class, EntityMetadataFactory.from(Account.class)));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi lấy danh sách tài khoản", e);
        }
    }
}
