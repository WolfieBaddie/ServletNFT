package com.t2404e.nftservlet.entity;

import com.t2404e.nftservlet.annotation.Column;
import com.t2404e.nftservlet.annotation.Id;
import com.t2404e.nftservlet.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="accounts")
public class Account {
    @Id(autoIncrement = true)
    @Column(name = "id", type="BIGINT", insertable = true)
    private long id;
    @Column(name = "username", type="VARCHAR(255)", insertable = true, updatable = false)
    private String username;
    @Column(name = "email", type="VARCHAR(255)", insertable = true, updatable = true)
    private String email;
    @Column(name = "password_hash", type="TEXT", insertable = true, updatable = true)
    private String passwordHash;
    @Column(name = "role_id", type="BIGINT", insertable = true, updatable = true)
    private long role_id;
    @Column(name = "created_at", type = "DATETIME",  insertable = true, updatable = false)
    private LocalDateTime created_at;
    @Column(name = "updated_at", type = "DATETIME",  insertable = true, updatable = true)
    private LocalDateTime updated_at;
    @Column(name = "deleted_at", type = "DATETIME",  insertable = true, updatable = true)
    private LocalDateTime deleted_at;
    @Column(name = "is_active", type = "TINYINT",  insertable = true, updatable = true)
    private int is_active;
}
