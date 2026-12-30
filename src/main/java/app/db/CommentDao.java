package app.db;

import java.sql.*;
import java.util.*;

public class CommentDao {
    public void init() throws SQLException {
        try (var c = Db.get(); var st = c.createStatement()) {
            st.execute("""
                create table if not exists comments(
                  id bigint generated always as identity primary key,
                  author varchar(64) not null,
                  text varchar(1000) not null,
                  created_at timestamp not null default current_timestamp
                )""");
        }
    }

    /** Додає запис і повертає згенерований id. */
    public long add(String author, String text) throws SQLException {
        try (var c = Db.get();
             var ps = c.prepareStatement("insert into comments(author,text) values(?,?)",
                     new String[]{"id"})) {
            ps.setString(1, author);
            ps.setString(2, text);
            ps.executeUpdate();
            try (var keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    public List<Map<String, Object>> list() throws SQLException {
        try (var c = Db.get();
             var ps = c.prepareStatement("select id,author,text,created_at from comments order by id desc");
             var rs = ps.executeQuery()) {
            var out = new ArrayList<Map<String, Object>>();
            while (rs.next()) {
                out.add(Map.of(
                        "id", rs.getLong("id"),
                        "author", rs.getString("author"),
                        "text", rs.getString("text"),
                        "createdAt", rs.getTimestamp("created_at").toInstant().toString()));
            }
            return out;
        }
    }
}
