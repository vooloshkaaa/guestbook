package sumdu.edu.ua.web.http;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.*;
import java.io.IOException;

public class BooksApiServlet extends BaseServlet {
    private final ObjectMapper om = new ObjectMapper();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        var page = books().search(req.getParameter("q"), integer(req.getParameter("page"), 0),
                integer(req.getParameter("size"), 10), req.getParameter("sort"));
        resp.setContentType("application/json; charset=UTF-8");
        om.writeValue(resp.getWriter(), page);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        var json = om.readTree(req.getInputStream());
        var book = books().add(json.path("title").asText(), json.path("author").asText(), json.path("pubYear").asInt());
        resp.setStatus(201);
        resp.setContentType("application/json; charset=UTF-8");
        om.writeValue(resp.getWriter(), book);
    }
}
