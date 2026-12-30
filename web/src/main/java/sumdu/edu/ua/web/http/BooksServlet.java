package sumdu.edu.ua.web.http;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

public class BooksServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo(), view = "books";
        if (path == null || path.equals("/")) {
            req.setAttribute("page", books().search(req.getParameter("q"), integer(req.getParameter("page"), 0),
                    integer(req.getParameter("size"), 10), req.getParameter("sort")));
        } else {
            long id = number(path.substring(1));
            req.setAttribute("book", books().get(id));
            req.setAttribute("comments", comments().list(id).getItems());
            view = "book-comments";
        }
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }
}
