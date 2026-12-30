package sumdu.edu.ua.core.port;
import sumdu.edu.ua.core.domain.*;
public interface CommentRepositoryPort {
    long add(long bookId, String author, String text);
    Page<Comment> list(long bookId, PageRequest request);
    Comment findById(long bookId, long commentId);
    void delete(long bookId, long commentId);
}
