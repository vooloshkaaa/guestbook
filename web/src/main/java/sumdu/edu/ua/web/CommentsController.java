package sumdu.edu.ua.web;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.slf4j.*;
import sumdu.edu.ua.core.service.*;
import java.util.Map;

public class CommentsController {
    private static final Logger log = LoggerFactory.getLogger(CommentsController.class);
    private final BookService books;
    private final CommentService comments;

    public CommentsController(BookService books, CommentService comments) {
        this.books = books;
        this.comments = comments;
    }

    record CommentRequest(long bookId, String author, String text) {}
    record CommentView(long id, long bookId, String author, String text, String createdAt) {}

    public void registerRoutes(Javalin app) {
        app.get("/api/books/{id}/comments", this::list);
        app.post("/api/comments", this::add);
        app.delete("/api/comments/{id}", this::delete);
    }

    private void list(Context ctx) {
        long bookId = Long.parseLong(ctx.pathParam("id"));
        books.get(bookId); // 404, якщо книги немає
        ctx.json(comments.list(bookId).getItems().stream()
                .map(c -> new CommentView(c.getId(), c.getBookId(), c.getAuthor(),
                        c.getText(), c.getCreatedAt().toString()))
                .toList());
    }

    private void add(Context ctx) {
        var r = ctx.bodyAsClass(CommentRequest.class);
        long id = comments.add(r.bookId(), r.author(), r.text());
        log.info("Comment created: id={}, bookId={}, author={}, length={}",
                id, r.bookId(), r.author().trim(), r.text().trim().length());
        ctx.status(201).json(Map.of("id", id));
    }

    private void delete(Context ctx) {
        long id = Long.parseLong(ctx.pathParam("id"));
        long bookId = Long.parseLong(ctx.queryParam("bookId"));
        comments.delete(bookId, id);
        log.info("Comment deleted: id={}, bookId={}", id, bookId);
        ctx.status(204);
    }
}
