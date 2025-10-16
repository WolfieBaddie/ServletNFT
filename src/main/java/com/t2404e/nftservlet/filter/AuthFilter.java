package com.t2404e.nftservlet.filter;

import com.t2404e.nftservlet.helper.JWTUtil;
import com.t2404e.nftservlet.repository.AccountRepositoryMysql;
import com.t2404e.nftservlet.entity.Account;
import com.t2404e.nftservlet.MySqlHelper;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.*;

public class AuthFilter implements Filter {

    // Những path KHÔNG yêu cầu xác thực (login, register, static, v.v.)
    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/auth/login", "/auth/register", "/auth/logout",
            "/assets/", "/static/", "/css/", "/js/", "/images/"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request  = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (isPublic(path) || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        // 1) Header Authorization
        String token = extractBearerFromHeader(request);

        // 2) Cookie (ưu tiên cookie tên "jwt" hoặc "Authorization")
        if (token == null) token = extractBearerFromCookie(request);

        // 3) Session
        if (token == null) token = (String) request.getSession().getAttribute("token");

        if (token == null || token.isBlank()) {
            // Nếu request là AJAX/API: trả 401; nếu là browser: redirect trang login
            if (wantsJson(request)) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Thiếu token xác thực");
            } else {
                response.sendRedirect(request.getContextPath() + "/auth/login");
            }
            return;
        }

        String username;
        try {
            username = JWTUtil.extractSubject(token);
        } catch (Exception e) {
            if (wantsJson(request)) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token không hợp lệ hoặc đã hết hạn");
            } else {
                response.sendRedirect(request.getContextPath() + "/auth/login?error=expired");
            }
            return;
        }

        try (Connection conn = new MySqlHelper().getConnection()) {
            AccountRepositoryMysql repo = new AccountRepositoryMysql(conn);
            Optional<Account> accOpt = repo.findByUsername(username);

            if (accOpt.isEmpty()) {
                if (wantsJson(request)) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Tài khoản không tồn tại");
                } else {
                    response.sendRedirect(request.getContextPath() + "/auth/login?error=notfound");
                }
                return;
            }

            Account acc = accOpt.get();
            String permissions = repo.findPermissionsById(acc.getId());

            request.setAttribute("username", username);
            request.setAttribute("account", acc);
            request.setAttribute("permissions", permissions);

            chain.doFilter(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            if (wantsJson(request)) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi xác thực: " + e.getMessage());
            } else {
                response.sendRedirect(request.getContextPath() + "/auth/login");
            }
        }
    }

    private boolean isPublic(String path) {
        if (path == null) return true;
        for (String p : PUBLIC_PATHS) {
            if (path.equals(p) || path.startsWith(p)) return true;
        }
        return false;
    }

    private boolean wantsJson(HttpServletRequest req) {
        String accept = req.getHeader("Accept");
        String xhr    = req.getHeader("X-Requested-With");
        return (accept != null && accept.contains("application/json")) ||
                "XMLHttpRequest".equalsIgnoreCase(xhr) ||
                "/api/".equalsIgnoreCase(prefixOf(req.getRequestURI()));
    }

    private String prefixOf(String uri) {
        if (uri == null) return "";
        int i = uri.indexOf('/', 1);
        return i > 0 ? uri.substring(0, i) : uri;
    }

    private String extractBearerFromHeader(HttpServletRequest req) {
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer ")) return h.substring(7).trim();
        return null;
    }

    private String extractBearerFromCookie(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if ("jwt".equalsIgnoreCase(c.getName())) {
                return c.getValue();
            }
            if ("Authorization".equalsIgnoreCase(c.getName())) {
                String v = c.getValue();
                if (v != null && v.startsWith("Bearer ")) return v.substring(7).trim();
            }
        }
        return null;
    }

    @Override public void init(FilterConfig filterConfig) {}
    @Override public void destroy() {}
}
