package com.t2404e.nftservlet;
import lombok.NoArgsConstructor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@NoArgsConstructor
public class MySqlHelper {
    private final String DB_URL = "jdbc:mysql://localhost:3306/";
    private final String DB_NAME = "nftservlet";
    private final String DB_USERNAME = "root";
    private final String DB_PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("❌ Không tìm thấy MySQL JDBC Driver", e);
        }
    }

    public Connection getConnection() {
        try{
            Connection conn = null;
            conn = DriverManager.getConnection(DB_URL + DB_NAME, DB_USERNAME, DB_PASSWORD);
            if(conn != null)
            {
                System.out.println("Connected to database");
            }
            return conn;
        }catch(SQLException e)
        {
            e.printStackTrace();
        }
        return null;
    }

    public void closeConnection(Connection conn)
    {
        try
        {
            if(conn != null)
            {
                conn.close();
            }
        }catch(SQLException e)
        {
            e.printStackTrace();
        }
    }

}
