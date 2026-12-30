package sumdu.edu.ua.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.slf4j.*;
import sumdu.edu.ua.core.domain.*;
import java.util.Map;

final class ErrorHandlers {
    private static final Logger log = LoggerFactory.getLogger(ErrorHandlers.class);

    static void register(Javalin app) {
        app.exception(ValidationException.class, (e, ctx) -> fail(ctx, 400, e.getMessage()));
        app.exception(NumberFormatException.class, (e, ctx) -> fail(ctx, 400, "invalid number"));
        app.exception(JsonProcessingException.class, (e, ctx) -> fail(ctx, 400, "invalid JSON"));
        app.exception(NotFoundException.class, (e, ctx) -> fail(ctx, 404, e.getMessage()));
        app.exception(ConflictException.class, (e, ctx) -> fail(ctx, 409, e.getMessage()));
        app.exception(Exception.class, (e, ctx) -> {
            log.error("Request processing error", e);
            ctx.status(500).json(Map.of("error", "Internal server error"));
        });
    }

    private static void fail(Context ctx, int status, String message) {
        log.warn("{} {} -> {}: {}", ctx.method(), ctx.path(), status, message);
        ctx.status(status).json(Map.of("error", message));
    }
}
