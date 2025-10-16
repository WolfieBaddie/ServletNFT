package com.t2404e.nftservlet.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.t2404e.nftservlet.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "nfts")
public class Nft {
    @Id(autoIncrement = true)
    @Column(name = "id", type="BIGINT", insertable = true, updatable = true)
    private long id;
    @Column(name = "name", type="VARCHAR(255)", insertable = true, updatable = true)
    private String name;
    @Column(name = "description", type="TEXT", insertable = true, updatable = true)
    private String description;
    @Column(name = "image_url", type = "VARCHAR(500)",  insertable = true, updatable = true)
    private String image_url;
    @Column(name = "price", type = "DECIMAL(18,8)",  insertable = true, updatable = true)
    private BigDecimal price;
    @Column(name = "currency", type = "VARCHAR(10)",  insertable = true, updatable = true)
    private String currency;
    @Column(name = "created_at", type = "DATETIME",  insertable = true, updatable = true)
    private LocalDateTime created_at;
    @Column(name = "updated_at", type = "DATETIME",  insertable = true, updatable = true)
    private LocalDateTime updated_at;
    @Column(name = "deleted_at", type = "DATETIME",  insertable = true, updatable = true)
    private LocalDateTime deleted_at;
    @Column(name = "creator_id", type="BIGINT", insertable = true, updatable = true)
    private long creator_id ;
    @Column(name = "owner_id", type="BIGINT", insertable = true, updatable = true)
    private long owner_id;
    @Column(name = "category", type="VARCHAR(255)", insertable = true, updatable = true)
    private String category;
    @Column(name = "status", type = "TINYINT",  insertable = true, updatable = true)
    private int status;
    @Column(name = "is_deleted", type = "TINYINT",  insertable = true, updatable = true)
    private int is_deleted;
}
