package sumdu.edu.ua.config;

import sumdu.edu.ua.core.service.*;
import sumdu.edu.ua.persistence.jdbc.*;

/** Єдине місце у web-модулі, яке знає про persistence. */
public record AppConfig(BookService books, CommentService comments) {
    public static AppConfig create() {
        DbInit.init();
        var bookRepo = new JdbcBookRepository();
        return new AppConfig(new BookService(bookRepo),
                new CommentService(new JdbcCommentRepository(), bookRepo));
    }
}
