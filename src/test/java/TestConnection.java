import com.t2404e.nftservlet.MySqlHelper;

public class TestConnection {
    public static void main(String[] args)
    {

        MySqlHelper mysql = new MySqlHelper();
        mysql.getConnection();
    }
}
