package com.t2404e.nftservlet.repository;

import com.t2404e.nftservlet.MySqlHelper;
import com.t2404e.nftservlet.entity.Nft;
import com.t2404e.nftservlet.repository.builder.QueryBuilder;
import com.t2404e.nftservlet.repository.mapper.EntityMapper;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NftRepositoryMySql extends BaseRepository<Nft>{
    private final MySqlHelper helper = new MySqlHelper();
    private final EntityMapper mapper = new EntityMapper();

    public NftRepositoryMySql(Connection conn)
    {
        super(conn, Nft.class);
    }

    // === Tìm tất cả NFT (chưa bị xóa mềm) ===
    @Override
    public List<Nft> findAll() throws SQLException {
        List<Nft> list = new ArrayList<>();

        QueryBuilder qb = QueryBuilder.create("nfts")
                .where("is_deleted = 0")
                .orderBy("created_at DESC")
                .debug(); // In ra SQL

        String sql = qb.buildSelect("*");
        System.out.println("[DEBUG][SQL findAll] " + sql);

        try (Connection conn = helper.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            qb.bindParams(ps);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Nft nft = new Nft();
                nft.setId(rs.getLong("id"));
                nft.setName(rs.getString("name"));
                nft.setDescription(rs.getString("description"));
                nft.setImage_url(rs.getString("image_url"));
                nft.setPrice(rs.getBigDecimal("price"));
                nft.setCurrency(rs.getString("currency"));
                nft.setCategory(rs.getString("category"));
                nft.setStatus(rs.getInt("status"));
                nft.setCreator_id(rs.getLong("creator_id"));
                nft.setOwner_id(rs.getLong("owner_id"));
                Timestamp created = rs.getTimestamp("created_at");
                if (created != null) nft.setCreated_at(created.toLocalDateTime());
                Timestamp updated = rs.getTimestamp("updated_at");
                if (updated != null) nft.setUpdated_at(updated.toLocalDateTime());
                list.add(nft);
            }
        }

        System.out.println("[DEBUG] findAll(): " + list.size() + " NFT(s) fetched");
        return list;
    }

    public List<Map<String, Object>> findAllWithCreator() throws SQLException {
        List<Map<String, Object>> result = new ArrayList<>();

        QueryBuilder qb = QueryBuilder.create("nfts n")
                .join("LEFT JOIN accounts a ON n.creator_id = a.id")
                .join("LEFT JOIN accounts_profile p ON a.id = p.account_id")
                .where("n.is_deleted = 0") // ✅ chỉ lấy bản chưa xóa mềm
                .orderBy("n.created_at DESC")
                .debug();

        String sql = qb.buildSelect(
                "n.id", "n.name", "n.description", "n.image_url", "n.price", "n.currency",
                "n.status", "n.created_at", "n.updated_at",
                "a.username AS creator_username", "p.wallet_address AS creator_wallet"
        );

        System.out.println("[DEBUG][SQL findAllWithCreator] " + sql);

        try (Connection conn = helper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            qb.bindParams(ps);

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int columnCount = meta.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String key = meta.getColumnLabel(i);
                        Object val = rs.getObject(i);
                        row.put(key, val);
                    }
                    result.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] findAllWithCreator failed: " + e.getMessage());
            throw e;
        }

        System.out.println("[DEBUG] Found " + result.size() + " NFT(s) with creator info.");
        return result;
    }

}
