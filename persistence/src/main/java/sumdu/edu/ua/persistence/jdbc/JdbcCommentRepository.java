package sumdu.edu.ua.persistence.jdbc;
import sumdu.edu.ua.core.domain.*;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import java.sql.*;
import java.util.ArrayList;

public class JdbcCommentRepository implements CommentRepositoryPort {
    public long add(long bookId, String author, String text) {
        try (var c = Db.get();
             var ps = c.prepareStatement("insert into comments(book_id,author,text) values (?,?,?)", new String[]{"id"})) {
            ps.setLong(1, bookId); ps.setString(2, author); ps.setString(3, text);
            ps.executeUpdate();
            try (var k = ps.getGeneratedKeys()) { k.next(); return k.getLong(1); }
        } catch (SQLException e) { throw new IllegalStateException("DB insert error", e); }
    }
    public Page<Comment> list(long bookId, PageRequest r) {
        try (var c = Db.get();
             var ps = c.prepareStatement("select * from comments where book_id=? order by id desc limit ? offset ?");
             var count = c.prepareStatement("select count(*) from comments where book_id=?")) {
            ps.setLong(1, bookId); ps.setInt(2, r.getSize()); ps.setLong(3, (long) r.getPage() * r.getSize());
            count.setLong(1, bookId);
            var items = new ArrayList<Comment>();
            try (var rs = ps.executeQuery()) { while (rs.next()) items.add(map(rs)); }
            try (var rs = count.executeQuery()) { rs.next(); return new Page<>(items, r, rs.getLong(1)); }
        } catch (SQLException e) { throw new IllegalStateException("DB query error", e); }
    }
    public Comment findById(long bookId, long id) {
        try (var c = Db.get(); var ps = c.prepareStatement("select * from comments where id=? and book_id=?")) {
            ps.setLong(1, id); ps.setLong(2, bookId);
            try (var rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new IllegalStateException("DB query error", e); }
    }
    public void delete(long bookId, long id) {
        try (var c = Db.get(); var ps = c.prepareStatement("delete from comments where id=? and book_id=?")) {
            ps.setLong(1, id); ps.setLong(2, bookId); ps.executeUpdate();
        } catch (SQLException e) { throw new IllegalStateException("DB delete error", e); }
    }
    private static Comment map(ResultSet rs) throws SQLException {
        return new Comment(rs.getLong("id"), rs.getLong("book_id"), rs.getString("author"),
                rs.getString("text"), rs.getTimestamp("created_at").toInstant());
    }
}
