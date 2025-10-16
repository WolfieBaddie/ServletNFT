package com.t2404e.nftservlet.repository;

import com.t2404e.nftservlet.MySqlHelper;
import com.t2404e.nftservlet.entity.Account;
import com.t2404e.nftservlet.entity.Roles;
import com.t2404e.nftservlet.repository.builder.SqlBuilder;
import com.t2404e.nftservlet.repository.mapper.EntityMapper;
import com.t2404e.nftservlet.repository.metadata.EntityMetadataFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RolesRepositoryMySql extends BaseRepository<Roles>{
    private final MySqlHelper helper = new MySqlHelper();
    private final EntityMapper mapper = new EntityMapper();
    private final String tableName;

    public RolesRepositoryMySql(Connection conn) {
        super(conn, Roles.class);
        this.tableName = EntityMetadataFactory.from(Roles.class).tableName();
    }

    public void create(Roles roles) {
        try (Connection conn = helper.getConnection();
             PreparedStatement ps = conn.prepareStatement(SqlBuilder.buildInsert(EntityMetadataFactory.from(Roles.class)))) {

            int index = 1;
            var meta = EntityMetadataFactory.from(Roles.class);
            for (var f : meta.insertable()) {
                f.setAccessible(true);
                ps.setObject(index++, f.get(roles));
            }
            ps.executeUpdate();
        } catch (SQLException | IllegalAccessException e) {
            throw new RuntimeException("Không thể tạo role mới", e);
        }
    }


}
