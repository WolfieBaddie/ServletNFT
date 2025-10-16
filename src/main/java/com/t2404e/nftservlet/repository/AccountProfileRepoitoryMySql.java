package com.t2404e.nftservlet.repository;

import com.t2404e.nftservlet.MySqlHelper;
import com.t2404e.nftservlet.entity.AccountProfile;
import com.t2404e.nftservlet.repository.mapper.EntityMapper;

import java.sql.Connection;

public class AccountProfileRepoitoryMySql extends BaseRepository<AccountProfile> {
    private final MySqlHelper helper = new MySqlHelper();
    private final EntityMapper mapper = new EntityMapper();

    public AccountProfileRepoitoryMySql(Connection conn) {
        super(conn, AccountProfile.class);
    }

}
