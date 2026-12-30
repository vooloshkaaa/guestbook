package sumdu.edu.ua.persistence.jdbc;
import java.sql.*;
public final class Db {
    private Db() {}
    public static Connection get() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE", "sa", "");
    }
}
