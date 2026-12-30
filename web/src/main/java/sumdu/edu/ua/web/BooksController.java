package sumdu.edu.ua.web;

import io.javalin.Javalin;
import io.javalin.http.Context;
import sumdu.edu.ua.core.service.BookService;

public class BooksController {
    private final BookService books;

    public BooksController(BookService books) { this.books = books; }

    record BookRequest(String title, String author, int pubYear) {}

    public void registerRoutes(Javalin app) {
        app.get("/api/books", this::getBooks);
        app.get("/api/books/{id}", this::getBook);
        app.post("/api/books", this::addBook);
    }

    private void getBooks(Context ctx) {
        String page = ctx.queryParam("page");
        String size = ctx.queryParam("size");
        ctx.json(books.search(ctx.queryParam("q"),
                page == null ? 0 : Integer.parseInt(page),
                size == null ? 20 : Integer.parseInt(size),
                ctx.queryParam("sort")));
    }

    private void getBook(Context ctx) {
        ctx.json(books.get(Long.parseLong(ctx.pathParam("id"))));
    }

    private void addBook(Context ctx) {
        var r = ctx.bodyAsClass(BookRequest.class);
        ctx.status(201).json(books.add(r.title(), r.author(), r.pubYear()));
    }
}
