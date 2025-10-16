package com.t2404e.nftservlet.helper;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;

/**
 * JWT Utility - tạo và xác thực token cho người dùng
 * An toàn, chuẩn Base64-URL, không còn lỗi Illegal base64 character '-'
 */
public class JWTUtil {

    // 🔐 Khóa bí mật 256-bit (ít nhất 32 ký tự)
    private static final String SECRET = "supersecretkeysupersecretkeysupersecretkey!"; // 256-bit
    private static final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    // Thời gian hết hạn mặc định: 60 phút
    private static final long EXPIRATION_MS = 60 * 60 * 1000;


    /**
     * Sinh token có vai trò & thời lượng tùy chỉnh
     */
    public static String generateToken(String userName, String role, int minutes) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(String.valueOf(userName))
                .setIssuer("nftservlet")
                .claim("role", role)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + minutes * 60 * 1000L))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Kiểm tra & giải mã token
     */
    public static Jws<Claims> verify(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }

    /**
     * Lấy username (hoặc userId) từ token
     */
    public static String extractSubject(String token) {
        return verify(token).getBody().getSubject();
    }

    /**
     * Lấy role từ token (nếu có)
     */
    public static String extractRole(String token) {
        Claims claims = verify(token).getBody();
        Object role = claims.get("role");
        return role != null ? role.toString() : null;
    }

    /**
     * Kiểm tra token còn hiệu lực hay không
     */
    public static boolean isExpired(String token) {
        Date exp = verify(token).getBody().getExpiration();
        return exp.before(new Date());
    }
}
