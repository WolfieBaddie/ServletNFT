package com.t2404e.nftservlet.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.t2404e.nftservlet.MySqlHelper;
import com.t2404e.nftservlet.annotation.*;
import com.t2404e.nftservlet.entity.*;
import com.t2404e.nftservlet.helper.JWTUtil;
import com.t2404e.nftservlet.repository.*;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/auth")
public class RegisterServlet {

    @GetMapping("/register")
    public String register() {
        return "/auth/register";
    }

    @PostMapping("/register")
    public void doRegister(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        ObjectMapper mapper = new ObjectMapper();
        MySqlHelper helper = new MySqlHelper();

        try (Connection conn = helper.getConnection()) {

            // === Parse JSON body ===
            Map<String, Object> body = mapper.readValue(req.getReader(), Map.class);
            Map<String, Object> accData = (Map<String, Object>) body.get("account");
            Map<String, Object> profData = (Map<String, Object>) body.get("profile");

            String username = getValue(accData, body, "username");
            String password = getValue(accData, body, "password");
            String email = getValue(accData, body, "email");
            String confirmPassword = getValue(accData, body, "confirm_password");

            // Validate input
            if (username.isBlank() || password.isBlank() || email.isBlank()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                mapper.writeValue(resp.getWriter(),
                        Map.of("error", "Thiếu thông tin bắt buộc (username, password, email)"));
                return;
            }
            if (!password.equals(confirmPassword)) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                mapper.writeValue(resp.getWriter(),
                        Map.of("error", "Xác nhận mật khẩu không khớp"));
                return;
            }

            // === Hash password với BCrypt ===
            String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));

            // === Tạo Account ===
            int roleId = getInt(profData, "role_id", getInt(body, "role_id", 2));
            Account account = new Account();
            account.setUsername(username);
            account.setPasswordHash(passwordHash);
            account.setEmail(email);
            account.setRole_id(roleId);
            account.setCreated_at(LocalDateTime.now());
            account.setUpdated_at(LocalDateTime.now());
            account.setDeleted_at(null);
            account.setIs_active(1);

            AccountRepositoryMysql accountRepo = new AccountRepositoryMysql(conn);
            accountRepo.save(account);

            // === Ghi log vào MongoDB ===
            AuditLog log = new AuditLog();
            log.setUser_id(account.getId());
            log.setAction("REGISTER");
            log.setOperation("INSERT");
            log.setTarget_id(account.getId());
            log.setTarget_table("accounts");
            log.setIp_address(req.getRemoteAddr());
            log.setUser_agent(req.getHeader("User-Agent"));
            log.setOld_data(null);
            log.setNew_data(Map.of(
                    "username", account.getUsername(),
                    "role_id", String.valueOf(account.getRole_id())
            ));
            new AuditLogRepositoryMongoDB().log(log);

            // === Tạo AccountProfile ===
            AccountProfile profile = new AccountProfile();
            profile.setAccount_id(account.getId());
            profile.setDisplay_name(getValue(profData, body, "display_name", "dispaly_name"));
            profile.setLocation(getValue(profData, body, "location"));
            profile.setPreferences(getValue(profData, body, "preferences"));
            profile.setWebsite_url(getValue(profData, body, "website_url", "wesbite_url"));
            profile.setSocial_links(getValue(profData, body, "social_links"));
            profile.setWallet_address(getValue(profData, body, "wallet_address"));
            profile.setCreated_at(LocalDateTime.now());
            profile.setUpdated_at(LocalDateTime.now());

            new AccountProfileRepoitoryMySql(conn).save(profile);

            // === Map role & cấp token ===
            String permissions = accountRepo.findPermissionsById(account.getId());

            String token = JWTUtil.generateToken(account.getUsername(), permissions, 120);

            // === Phản hồi JSON ===
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Đăng ký thành công");
            response.put("userId", account.getId());
            response.put("token", token);

            mapper.writeValue(resp.getWriter(), response);

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), Map.of("error", "Lỗi đăng ký: " + e.getMessage()));
        }
    }

    // ------------------ Helpers ------------------
    private static String getValue(Map<String, Object> primary, Map<String, Object> fallback, String... keys) {
        for (String key : keys) {
            String val = getStr(primary, key);
            if (!val.isEmpty()) return val;
            val = getStr(fallback, key);
            if (!val.isEmpty()) return val;
        }
        return "";
    }

    private static String getStr(Map<String, Object> m, String key) {
        if (m == null) return "";
        Object v = m.get(key);
        return v == null ? "" : v.toString().trim();
    }

    private static int getInt(Map<String, Object> m, String key, int def) {
        String s = getStr(m, key);
        if (s.isEmpty()) return def;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
