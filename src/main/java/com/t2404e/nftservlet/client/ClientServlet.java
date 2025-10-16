package com.t2404e.nftservlet.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.t2404e.nftservlet.MySqlHelper;
import com.t2404e.nftservlet.annotation.Controller;
import com.t2404e.nftservlet.annotation.GetMapping;
import com.t2404e.nftservlet.annotation.RequestMapping;
import com.t2404e.nftservlet.repository.NftRepositoryMySql;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;

@Controller
@RequestMapping("/client")
public class ClientServlet {
    @GetMapping("/view")
    public String dashboard() {
        return "listNft";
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
}
