package sumdu.edu.ua.web.http;
import jakarta.servlet.http.HttpServlet;
import sumdu.edu.ua.core.domain.ValidationException;
import sumdu.edu.ua.core.service.*;

abstract class BaseServlet extends HttpServlet {
    BookService books() { return (BookService) getServletContext().getAttribute("bookService"); }
    CommentService comments() { return (CommentService) getServletContext().getAttribute("commentService"); }
    static long number(String s) {
        try { return Long.parseLong(s); }
        catch (NumberFormatException e) { throw new ValidationException("not a number: " + s); }
    }
    static int integer(String s, int def) {
        if (s == null || s.isBlank()) return def;
        try { return Integer.parseInt(s); }
        catch (NumberFormatException e) { throw new ValidationException("not a number: " + s); }
    }
}
