package com.t2404e.nftservlet.controller;

import com.t2404e.nftservlet.MySqlHelper;
import com.t2404e.nftservlet.annotation.Controller;
import com.t2404e.nftservlet.annotation.GetMapping;
import com.t2404e.nftservlet.annotation.PostMapping;
import com.t2404e.nftservlet.annotation.RequestMapping;
import com.t2404e.nftservlet.entity.Account;
import com.t2404e.nftservlet.helper.JWTUtil;
import com.t2404e.nftservlet.repository.AccountRepositoryMysql;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.util.*;

@Controller
@RequestMapping("/auth")
public class LoginServlet {

    @GetMapping("/login")
    public String Login() {
        return "/auth/login";
    }

    @PostMapping("/login")
    public void doLogin(HttpServletRequest req, HttpServletResponse res)
            throws IOException, ServletException {
        res.setContentType("text/html;charset=UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        Map<String, String> errors = new HashMap<>();

        //Validate input
        if (username == null || username.isBlank()) {
            errors.put("username", "Tên đăng nhập không được để trống");
        }
        if (password == null || password.isBlank()) {
            errors.put("password", "Mật khẩu không được để trống");
        }

        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/auth/login.jsp").forward(req, res);
            return;
        }

        try (Connection conn = new MySqlHelper().getConnection()) {
            AccountRepositoryMysql repo = new AccountRepositoryMysql(conn);

            Optional<Account> accOpt = repo.findByUsername(username);

            if (accOpt.isEmpty()) {
                errors.put("login", "Tài khoản không tồn tại");
                req.setAttribute("errors", errors);
                req.getRequestDispatcher("/auth/login.jsp").forward(req, res);
                return;
            }

            Account acc = accOpt.get();

            if (!BCrypt.checkpw(password, acc.getPasswordHash())) {
                errors.put("login", "Sai mật khẩu");
                req.setAttribute("errors", errors);
                req.getRequestDispatcher("/auth/login.jsp").forward(req, res);
                return;
            }

            //Lấy quyền
            String permissions = repo.findPermissionsById(acc.getId());
            //Sinh token
            String token = JWTUtil.generateToken(acc.getUsername(), permissions, 120);


            // Lưu session (tuỳ bạn có dùng hay không)
            req.getSession().setAttribute("token", token);
            req.getSession().setAttribute("username", acc.getUsername());
            req.getSession().setAttribute("role", permissions);

            // Set cookie JWT để trình duyệt tự gửi trong các request sau
            Cookie jwt = new Cookie("jwt", token);
            jwt.setHttpOnly(true);       // chặn JS đọc (an toàn hơn)
            jwt.setPath("/");            // gửi cho mọi path
            jwt.setMaxAge(120 * 60);     // 120 phút
            // Nếu có HTTPS:
            // jwt.setSecure(true);
            // Cookie SameSite (tùy server hỗ trợ): response.addHeader("Set-Cookie", "jwt=" + token + "; Path=/; HttpOnly; SameSite=Lax");
            res.addCookie(jwt);

            //Điều hướng theo role
            switch (permissions) {
                case "admin":
                    res.sendRedirect(req.getContextPath() + "/admin/dashboard");
                    break;
                case "viewer":
                    res.sendRedirect(req.getContextPath() + "/gallery");
                    break;
                case "creator":
                    res.sendRedirect(req.getContextPath() + "/gallery");
                    break;
                default:
                    res.sendRedirect(req.getContextPath() + "/gallery");
                    break;
            }

        } catch (Exception e) {
            e.printStackTrace();
            errors.put("system", "Lỗi hệ thống: " + e.getMessage());
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("WEB-INF/auth/login.jsp").forward(req, res);
        }
    }
}
