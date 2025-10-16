package com.t2404e.nftservlet.repository;
import com.t2404e.nftservlet.entity.OAuthAccount;

public interface OAuthAccountRepostiory {
OAuthAccount addOAuthAccount(OAuthAccount oauth_account);
OAuthAccount findAccountById(long id);
OAuthAccount findAccountByEmail(String email);
boolean deletedOAuthAccountById(long id);
}
