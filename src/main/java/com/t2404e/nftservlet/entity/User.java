package com.t2404e.nftservlet.entity;

import com.t2404e.nftservlet.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {
    @Id(autoIncrement = true)
    @Column(name="id", type="BIGINT")
    private Long id;

    @Column(name="name", type="NVARCHAR(255)")
    String name;

    @Column(name="email", type="NVARCHAR(255)")
    String email;


    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
