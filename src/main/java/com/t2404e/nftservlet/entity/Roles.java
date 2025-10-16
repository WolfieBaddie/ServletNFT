package com.t2404e.nftservlet.entity;

import com.t2404e.nftservlet.annotation.Column;
import com.t2404e.nftservlet.annotation.Id;
import com.t2404e.nftservlet.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "roles")
public class Roles {
    @Id(autoIncrement = true)
    @Column(name = "id", type="BIGINT", insertable = true)
    private long id;

    @Column(name = "name", type="VARCHAR(100)", insertable = true)
    private String name;
}
