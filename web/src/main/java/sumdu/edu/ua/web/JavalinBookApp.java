package sumdu.edu.ua.web;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import org.slf4j.*;
import sumdu.edu.ua.config.AppConfig;

public class JavalinBookApp {
    private static final Logger log = LoggerFactory.getLogger(JavalinBookApp.class);

    public static void main(String[] args) {
        var services = AppConfig.create();
        var app = Javalin.create(config -> config.staticFiles.add("/public", Location.CLASSPATH));

        app.before(ctx -> log.info("{} {}", ctx.method(), ctx.path()));
        app.after(ctx -> log.info("Response status: {}", ctx.status()));

        new BooksController(services.books()).registerRoutes(app);
        new CommentsController(services.books(), services.comments()).registerRoutes(app);
        ErrorHandlers.register(app);

        app.start(8080);
    }
}
