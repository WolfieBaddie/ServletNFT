package com.t2404e.nftservlet.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor @NoArgsConstructor
public class RegisterInformation {
    private String username;
    private String password;
    private String confirm_password;
    private String email;

    private String display_name;
    private String bio;
    private String location;
    private String website_url;
    private String social_links;
    private String wallet_address;


}
