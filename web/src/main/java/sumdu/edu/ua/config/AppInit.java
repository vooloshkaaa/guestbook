package sumdu.edu.ua.config;
import jakarta.servlet.*;
import sumdu.edu.ua.core.service.*;
import sumdu.edu.ua.persistence.jdbc.*;

/** Композиційний корінь: єдине місце, яке знає про persistence. */
public class AppInit implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent e) {
        DbInit.init();
        var books = new JdbcBookRepository();
        var ctx = e.getServletContext();
        ctx.setAttribute("bookService", new BookService(books));
        ctx.setAttribute("commentService", new CommentService(new JdbcCommentRepository(), books));
    }
}
