package com.t2404e.nftservlet.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.t2404e.nftservlet.annotation.*;

import java.time.LocalDateTime;
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="accounts_profile")
public class AccountProfile {
    @Id(autoIncrement = true)
    @Column(name = "id", type = "BIGINT", insertable = true)
    private long id;
    @Column(name = "account_id", type="BIGINT", insertable = true)
    private long account_id;
    @Column(name = "display_name", type="VARCHAR(255)", insertable = true, updatable = true)
    private String display_name;
    @Column(name = "avatar_url", type="VARCHAR(500)", insertable = true, updatable = true)
    private String avatar_url;
    @Column(name = "bio", type="TEXT", insertable = true, updatable = true)
    private String bio;
    @Column(name = "location", type="VARCHAR(255)", insertable = true, updatable = true)
    private String location;
    @Column(name = "website_url", type="VARCHAR(500)", insertable = true, updatable = true)
    private String website_url;
    @Column(name = "social_links", type="LONGTEXT", insertable = true, updatable = true)
    private String social_links;
    @Column(name = "wallet_address", type="VARCHAR(128)", insertable = true, updatable = true)
    private String wallet_address;
    @Column(name = "preferences", type="LONGTEXT", insertable = true, updatable = true)
    private String preferences;
    @Column(name = "created_at", type = "DATETIME",  insertable = true)
    private LocalDateTime created_at;
    @Column(name = "updated_at", type="DATETIME")
    private LocalDateTime updated_at;
    @Column(name= "deleted_at", type="DATETIME" )
    private LocalDateTime deleted_at;
}

