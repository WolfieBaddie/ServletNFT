package com.t2404e.nftservlet.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.checkerframework.checker.units.qual.A;

import java.sql.Timestamp;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OAuthAccount {
    private long id;
    private long account_id;
    private String provider_account_id;
    private String email;
    private String name;
    private String avatar_url;
    private Timestamp created_at;
    private Timestamp updated_at;
}
