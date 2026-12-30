package sumdu.edu.ua.web.http;
import jakarta.servlet.http.*;
import org.slf4j.*;
import java.io.IOException;

public class CommentsServlet extends BaseServlet {
    private static final Logger log = LoggerFactory.getLogger(CommentsServlet.class);

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long bookId = number(req.getParameter("bookId"));
        if ("delete".equalsIgnoreCase(req.getParameter("_method"))) {
            remove(bookId, number(req.getParameter("commentId")));
        } else {
            String author = req.getParameter("author"), text = req.getParameter("text");
            long id = comments().add(bookId, author, text);
            log.info("Comment created: id={}, bookId={}, author={}, length={}", id, bookId, author.trim(), text.trim().length());
        }
        resp.sendRedirect(req.getContextPath() + "/books/" + bookId);
    }
    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        remove(number(req.getParameter("bookId")), number(req.getParameter("commentId")));
        resp.setStatus(204);
    }
    private void remove(long bookId, long commentId) {
        comments().delete(bookId, commentId);
        log.info("Comment deleted: id={}, bookId={}", commentId, bookId);
    }
}
