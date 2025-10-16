package com.t2404e.nftservlet.repository;

import com.t2404e.nftservlet.MySqlHelper;
import com.t2404e.nftservlet.entity.OAuthAccount;
import com.t2404e.nftservlet.repository.AuditLogRepositoryMongoDB;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Map;

public class OAuthAccountRepositoryMySql implements OAuthAccountRepostiory {
    private static MySqlHelper helper;
    private static AuditLogRepositoryMongoDB auditLogRepository;
    private final SimpleDateFormat TIMESTAMP_FORMAT = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
    @Override
    public OAuthAccount addOAuthAccount(OAuthAccount oauth_account) {
        try
        {
            Connection conn = helper.getConnection();
            PreparedStatement ps = conn.prepareStatement("insert into oauth_account values(?,?,?,?,?,?)");
            ps.setLong(1,oauth_account.getAccount_id());
            ps.setString(2,oauth_account.getProvider_account_id());
            ps.setString(3, oauth_account.getEmail());
            ps.setString(4, oauth_account.getName());
            ps.setString(5, oauth_account.getAvatar_url());
            ps.setTimestamp(6, Timestamp.from(Instant.now()));

            int rowsAffected = ps.executeUpdate();
            if(rowsAffected > 0)
            {
                System.out.println("Add oauth_account successfully");
            }
            else
            {
                System.err.println("Unable to add oauth_account`");
            }
        }
        catch(SQLException e)
        {
            e.printStackTrace();
        }
        return oauth_account;
    }

    @Override
    public OAuthAccount findAccountByEmail(String email) {
        return null;
    }

    @Override
    public OAuthAccount findAccountById(long id) {
        OAuthAccount oauth_account = null;
        try
        {
            Connection conn = helper.getConnection();
            PreparedStatement ps = conn.prepareStatement(  "SELECT account_id FROM oauth_accounts WHERE provider_user_id = ?");
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if(rs.next())
            {
                oauth_account.setId(rs.getLong("account_id"));
                oauth_account.setEmail(rs.getString("email"));
                oauth_account.setName(rs.getString("name"));
                oauth_account.setAvatar_url(rs.getString("avatar_url"));
                oauth_account.setCreated_at(rs.getTimestamp("created_at"));
                oauth_account.setUpdated_at(rs.getTimestamp("updated_at"));
            }
            else
            {
                return null;
            }
        }catch(SQLException e)
        {
            e.printStackTrace();
        }
        return oauth_account;
    }

    @Override
    public boolean deletedOAuthAccountById(long id) {
        return false;
    }
}
