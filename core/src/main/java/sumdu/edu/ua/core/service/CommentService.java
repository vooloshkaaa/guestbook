package sumdu.edu.ua.core.service;
import sumdu.edu.ua.core.domain.*;
import sumdu.edu.ua.core.port.*;
import java.time.*;

public class CommentService {
    private static final Duration DELETE_WINDOW = Duration.ofHours(24);
    private final CommentRepositoryPort comments;
    private final CatalogRepositoryPort books;
    public CommentService(CommentRepositoryPort comments, CatalogRepositoryPort books) {
        this.comments = comments; this.books = books;
    }
    public Page<Comment> list(long bookId) {
        return comments.list(bookId, new PageRequest(0, 100, "id"));
    }
    public long add(long bookId, String author, String text) {
        if (books.findById(bookId) == null) throw new NotFoundException("book not found");
        return comments.add(bookId, Text.require(author, "author", 64), Text.require(text, "text", 1000));
    }
    public void delete(long bookId, long commentId) {
        Comment c = comments.findById(bookId, commentId);
        if (c == null) throw new NotFoundException("comment not found");
        if (Duration.between(c.getCreatedAt(), Instant.now()).compareTo(DELETE_WINDOW) > 0)
            throw new ConflictException("comment is older than 24 hours");
        comments.delete(bookId, commentId);
    }
}
