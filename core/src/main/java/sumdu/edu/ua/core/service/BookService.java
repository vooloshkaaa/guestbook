package sumdu.edu.ua.core.service;
import sumdu.edu.ua.core.domain.*;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import java.util.Set;

public class BookService {
    private final CatalogRepositoryPort repo;
    public BookService(CatalogRepositoryPort repo) { this.repo = repo; }

    public Page<Book> search(String q, int page, int size, String sort) {
        String s = sort == null || sort.isBlank() ? "id" : sort;
        if (page < 0 || page > 100_000 || size < 1 || size > 100) throw new ValidationException("invalid page or size");
        if (!Set.of("id", "title", "author", "year").contains(s)) throw new ValidationException("sort: id, title, author, year");
        return repo.search(q, new PageRequest(page, size, s));
    }
    public Book get(long id) {
        Book b = repo.findById(id);
        if (b == null) throw new NotFoundException("book not found");
        return b;
    }
    public Book add(String title, String author, int year) {
        if (year <= 0) throw new ValidationException("invalid pubYear");
        return repo.add(Text.require(title, "title", 255), Text.require(author, "author", 255), year);
    }
}
