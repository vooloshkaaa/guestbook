package app.web;

import app.db.CommentDao;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.sql.SQLException;

public class CommentsServlet extends HttpServlet {
    private static final Logger log = LoggerFactory.getLogger(CommentsServlet.class);
    private final CommentDao dao = new CommentDao();
    private final ObjectMapper om = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            var list = dao.list();
            resp.setContentType("application/json; charset=UTF-8");
            om.writeValue(resp.getWriter(), list);
        } catch (SQLException e) {
            log.error("Failed to read comments", e);
            fail(resp, 500, "DB error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String author = trim(req.getParameter("author"));
        String text = trim(req.getParameter("text"));

        if (author.isEmpty() || author.length() > 64) {
            fail(resp, 400, "author: required, max 64");
            return;
        }
        if (text.isEmpty() || text.length() > 1000) {
            fail(resp, 400, "text: required, max 1000");
            return;
        }
        try {
            long id = dao.add(author, text);
            log.info("New comment: id={}, author={}, length={}", id, author, text.length());
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (SQLException e) {
            log.error("Failed to save comment", e);
            fail(resp, 500, "DB error");
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static void fail(HttpServletResponse resp, int status, String msg) throws IOException {
        resp.setStatus(status);
        resp.setContentType("text/plain; charset=UTF-8");
        resp.getWriter().write(msg);
    }
}
