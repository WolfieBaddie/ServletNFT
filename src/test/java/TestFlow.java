import com.t2404e.nftservlet.entity.User;
import com.t2404e.nftservlet.repository.BaseRepository;
import com.t2404e.nftservlet.schema.SchemaGenerator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

public class TestFlow {
    public static void main(String[] args) throws Exception {
        // 1️⃣ Tạo connection tới H2 in-memory DB
        Connection conn = DriverManager.getConnection("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa", "");

        // 2️⃣ Tự động drop + create table
        SchemaGenerator.dropAndCreateTable(conn, User.class);

        // 3️⃣ CRUD test
        BaseRepository<User> repo = new BaseRepository<>(conn, User.class);
        repo.save(new User("alice", "alice@gmail.com"));
        repo.save(new User("bob", "bob@gmail.com"));

        List<User> users = repo.findAll();
        System.out.println("📋 Danh sách user:");
        users.forEach(u -> System.out.println(u.getName() + " - " + u.getEmail()));

        conn.close();
    }

}
