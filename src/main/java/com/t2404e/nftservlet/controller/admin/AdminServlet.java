package com.t2404e.nftservlet.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.t2404e.nftservlet.MySqlHelper;
import com.t2404e.nftservlet.annotation.*;
import com.t2404e.nftservlet.entity.AuditLog;
import com.t2404e.nftservlet.entity.Nft;
import com.t2404e.nftservlet.repository.AuditLogRepositoryMongoDB;
import com.t2404e.nftservlet.repository.NftRepositoryMySql;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminServlet {

    @GetMapping("/dashboard")
    public String dashboard() {
        return "/admin/dashboard";
    }

    @GetMapping("/createNft")
    public String createNft() {
        return "/admin/createNft";
    }

    @GetMapping("/nftListJson")
    public void getNftListJson(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");

        try (Connection conn = new MySqlHelper().getConnection()) {
            NftRepositoryMySql repo = new NftRepositoryMySql(conn);
            var list = repo.findAllWithCreator();

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            mapper.writeValue(res.getWriter(), list);  // JSON đầy đủ
        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.getWriter().write("{\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}");
        }
    }

    @PutMapping("/updateNft")
    public void updateNft(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");

        System.out.println("\n[DEBUG] === Nhận request PUT /admin/updateNft ===");
        System.out.println("[DEBUG] Method: " + req.getMethod());
        System.out.println("[DEBUG] Content-Type: " + req.getContentType());

        try (
                BufferedReader reader = req.getReader();
                Connection conn = new MySqlHelper().getConnection()
        ) {
            // Đọc body JSON
            StringBuilder jsonBody = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBody.append(line);
            }
            System.out.println("[DEBUG] Raw JSON body: " + jsonBody);

            // Parse JSON thành đối tượng Nft
            NftRepositoryMySql repo = new NftRepositoryMySql(conn);
            ObjectMapper mapper = new ObjectMapper();
            mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
            Nft nft = mapper.readValue(jsonBody.toString(), Nft.class);

            System.out.println("[DEBUG] NFT object sau khi parse:");
            System.out.println("        ID: " + nft.getId());
            System.out.println("        Name: " + nft.getName());
            System.out.println("        Image: " + nft.getImage_url());
            System.out.println("        Price: " + nft.getPrice());
            System.out.println("        Owner: " + nft.getOwner_id());
            System.out.println("        Status: " + nft.getStatus());
            System.out.println("        Creator: " + nft.getCreator_id());

            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            nft.setUpdated_at(LocalDateTime.now());
            nft.setCreated_at(LocalDateTime.now());
            System.out.println("[DEBUG] updated_at = " + nft.getUpdated_at());

            // Kiểm tra ID hợp lệ
            if (nft.getId() <= 0) {
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                res.getWriter().write("{\"error\": \"Thiếu ID NFT để cập nhật\"}");
                System.out.println("[DEBUG] Thiếu ID NFT");
                return;
            }

            if(repo.existsById(nft.getId()))
            {
                System.out.println("[DEBUG] Kết nối DB thành công, bắt đầu xóa mềm NFT ID=" + nft.getId());
            }
            else
            {
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // Gọi repository cập nhật
            System.out.println("[DEBUG] Kết nối DB thành công, bắt đầu update NFT...");
            repo.update(nft);
            System.out.println("[DEBUG] Đã cập nhật NFT thành công trong database.");

            // Response
            res.getWriter().write("{\"success\": true, \"message\": \"Đã cập nhật NFT thành công\"}");
            System.out.println("[DEBUG] Response JSON đã gửi cho client.");
        } catch (Exception e) {
            System.out.println("[DEBUG] Lỗi trong quá trình update NFT:");
            e.printStackTrace();
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.getWriter().write("{\"error\": \"" + e.getMessage().replace("\"", "\\\"") + "\"}");
        }
    }



    @PostMapping("/createNft")
    public void doCreateNft(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html;charset=UTF-8");

        Map<String, String> errors = new HashMap<>();

        // === Lấy input ===
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        String image_url = req.getParameter("image_url"); // <-- đúng tên field JSP
        String priceStr = req.getParameter("price");
        String currency = req.getParameter("currency");
        String creatorStr = req.getParameter("creator_id");
        String ownerStr = req.getParameter("owner_id");
        String category = req.getParameter("category");
        String statusStr = req.getParameter("status");

        // === Validate ===
        if (name == null || name.isBlank()) errors.put("name", "Tên NFT không được để trống");
        if(name.length() < 5) errors.put("name_length", "Tên NFT phải dài hơn 5 kí tự");
        if (image_url == null || image_url.isBlank()) errors.put("image_url", "Hình ảnh không được trống");

        BigDecimal price = null;
        try {
            price = new BigDecimal(priceStr);
            if (price.compareTo(BigDecimal.ZERO) <= 0)
                errors.put("price", "Giá phải lớn hơn 0");
        } catch (Exception e) {
            errors.put("price", "Giá không hợp lệ");
        }

        long creator_id = 0;
        try {
            creator_id = Long.parseLong(creatorStr);
            if (creator_id <= 0) errors.put("creator_id", "Creator ID không hợp lệ");
        } catch (Exception e) {
            errors.put("creator_id", "Creator ID không hợp lệ");
        }

        Long owner_id = null;
        try {
            if (ownerStr != null && !ownerStr.isBlank())
                owner_id = Long.parseLong(ownerStr);
        } catch (Exception ignored) { }

        int status = 0;
        try {
            status = Integer.parseInt(statusStr);
        } catch (Exception e) {
            status = 1; // mặc định published
        }

        // === Nếu lỗi, forward lại JSP ===
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/WEB-INF/admin/createNft.jsp").forward(req, res);
            return;
        }

        // === Lưu DB ===
        try (Connection conn = new MySqlHelper().getConnection()) {
            NftRepositoryMySql nftRepo = new NftRepositoryMySql(conn);
            Nft nft = new Nft();

            nft.setName(name);
            nft.setDescription(description);
            nft.setImage_url(image_url);
            nft.setPrice(price);
            nft.setCurrency(currency);
            nft.setCreator_id(creator_id);
            nft.setOwner_id(owner_id != null ? owner_id : creator_id);
            nft.setCategory(category);
            nft.setStatus(status);
            nft.setCreated_at(LocalDateTime.now());
            nft.setUpdated_at(LocalDateTime.now());

            nftRepo.save(nft);

            // === Ghi log vào MongoDB ===
            AuditLog log = new AuditLog();
            log.setUser_id(creator_id);
            log.setAction("CREATE NFT");
            log.setOperation("INSERT");
            log.setTarget_id(nft.getId());
            log.setTarget_table("nfts");
            log.setIp_address(req.getRemoteAddr());
            log.setUser_agent(req.getHeader("User-Agent"));
            log.setOld_data(null);
            log.setNew_data(Map.of(
                    "nft_name", nft.getName(),
                    "price", nft.getPrice().toString()
            ));
            new AuditLogRepositoryMongoDB().log(log);

            // === Thông báo & chuyển hướng ===
            res.sendRedirect(req.getContextPath() + "/admin/dashboard?created=success");

        } catch (Exception e) {
            e.printStackTrace();
            errors.put("system", "Lỗi hệ thống: " + e.getMessage());
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/WEB-INF/admin/createNft.jsp").forward(req, res);
        }
    }

    @PutMapping("/softDeleteNft")
    public void softDeleteNft(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        System.out.println("\n[DEBUG] === Nhận request PUT /admin/softDeleteNft ===");

        try (
                BufferedReader reader = req.getReader();
                Connection conn = new MySqlHelper().getConnection()
        ) {
            // === Đọc JSON body ===
            NftRepositoryMySql repo = new NftRepositoryMySql(conn);
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            System.out.println("[DEBUG] Raw JSON body: " + sb);

            ObjectMapper mapper = new ObjectMapper();
            long nftId = mapper.readTree(sb.toString()).get("id").asLong();

            // === Kiểm tra hợp lệ ===
            if (nftId <= 0) {
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                res.getWriter().write("{\"error\": \"Thiếu ID NFT để xóa mềm\"}");
                System.out.println("[DEBUG] Thiếu ID NFT");
                return;
            }


            // === Thực hiện soft delete ===

            if(repo.existsById(nftId))
            {
                System.out.println("[DEBUG] Kết nối DB thành công, bắt đầu xóa mềm NFT ID=" + nftId);
                repo.softDelete(nftId);
            }
            else
            {
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }


            // === Ghi log vào MongoDB (nếu có kết nối) ===
            AuditLog log = new AuditLog();
            log.setUser_id(0); // bạn có thể thay bằng ID user thực tế lấy từ session JWT
            log.setAction("SOFT DELETE NFT");
            log.setOperation("UPDATE");
            log.setTarget_id(nftId);
            log.setTarget_table("nfts");
            log.setIp_address(req.getRemoteAddr());
            log.setUser_agent(req.getHeader("User-Agent"));log.setOld_data(Map.of("id", String.valueOf(nftId)));
            log.setNew_data(Map.of(
                    "is_deleted", "true",
                    "deleted_at", LocalDateTime.now().toString()
            ));
            new AuditLogRepositoryMongoDB().log(log);

            // === Phản hồi thành công ===
            res.getWriter().write("{\"success\": true, \"message\": \"Đã xóa mềm NFT thành công\"}");
            System.out.println("[DEBUG] Đã xóa mềm NFT ID=" + nftId);
        } catch (Exception e) {
            System.out.println("[DEBUG] Lỗi trong quá trình soft delete NFT:");
            e.printStackTrace();
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.getWriter().flush();
        }
    }
}
