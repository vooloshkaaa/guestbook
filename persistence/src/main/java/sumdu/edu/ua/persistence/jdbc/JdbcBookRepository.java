package sumdu.edu.ua.persistence.jdbc;
import sumdu.edu.ua.core.domain.*;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import java.sql.*;
import java.util.ArrayList;

public class JdbcBookRepository implements CatalogRepositoryPort {
    public Page<Book> search(String q, PageRequest r) {
        String where = " from books where lower(title) like ? or lower(author) like ?";
        String pattern = "%" + (q == null ? "" : q.trim().toLowerCase()) + "%";
        String order = switch (r.getSort()) {
            case "title" -> "title"; case "author" -> "author"; case "year" -> "pub_year"; default -> "id desc";
        };
        try (var c = Db.get();
             var ps = c.prepareStatement("select *" + where + " order by " + order + " limit ? offset ?");
             var count = c.prepareStatement("select count(*)" + where)) {
            ps.setString(1, pattern); ps.setString(2, pattern);
            ps.setInt(3, r.getSize()); ps.setLong(4, (long) r.getPage() * r.getSize());
            count.setString(1, pattern); count.setString(2, pattern);
            var items = new ArrayList<Book>();
            try (var rs = ps.executeQuery()) { while (rs.next()) items.add(map(rs)); }
            try (var rs = count.executeQuery()) { rs.next(); return new Page<>(items, r, rs.getLong(1)); }
        } catch (SQLException e) { throw new IllegalStateException("DB query error", e); }
    }
    public Book findById(long id) {
        try (var c = Db.get(); var ps = c.prepareStatement("select * from books where id = ?")) {
            ps.setLong(1, id);
            try (var rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new IllegalStateException("DB query error", e); }
    }
    public Book add(String title, String author, int year) {
        try (var c = Db.get();
             var ps = c.prepareStatement("insert into books(title,author,pub_year) values (?,?,?)", new String[]{"id"})) {
            ps.setString(1, title); ps.setString(2, author); ps.setInt(3, year);
            ps.executeUpdate();
            try (var k = ps.getGeneratedKeys()) { k.next(); return new Book(k.getLong(1), title, author, year); }
        } catch (SQLException e) { throw new IllegalStateException("DB insert failed", e); }
    }
    private static Book map(ResultSet rs) throws SQLException {
        return new Book(rs.getLong("id"), rs.getString("title"), rs.getString("author"), rs.getInt("pub_year"));
    }
}
