package sumdu.edu.ua.web.error;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.*;
import sumdu.edu.ua.core.domain.*;
import java.io.IOException;
import java.util.Map;

public class ErrorFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(ErrorFilter.class);
    private final ObjectMapper om = new ObjectMapper();

    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException {
        var req = (HttpServletRequest) request;
        var resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        var wrapped = new HttpServletResponseWrapper(resp) {
            @Override public void sendError(int code, String msg) throws IOException { write(req, resp, code, msg, null); }
            @Override public void sendError(int code) throws IOException { write(req, resp, code, null, null); }
        };
        try { chain.doFilter(req, wrapped); }
        catch (ValidationException e) { write(req, resp, 400, e.getMessage(), null); }
        catch (JsonProcessingException e) { write(req, resp, 400, "invalid JSON", null); }
        catch (NotFoundException e) { write(req, resp, 404, e.getMessage(), null); }
        catch (ConflictException e) { write(req, resp, 409, e.getMessage(), null); }
        catch (Exception e) { write(req, resp, 500, "internal error", e); }
    }
    private void write(HttpServletRequest req, HttpServletResponse resp, int code, String msg, Exception e) throws IOException {
        String message = msg == null ? "error" : msg;
        if (code >= 500) log.error("{} {} -> {}: {}", req.getMethod(), req.getRequestURI(), code, message, e);
        else log.warn("{} {} -> {}: {}", req.getMethod(), req.getRequestURI(), code, message);
        if (resp.isCommitted()) return;
        resp.reset();
        resp.setStatus(code);
        resp.setContentType("application/json; charset=UTF-8");
        om.writeValue(resp.getWriter(), Map.of("status", code, "error", message, "path", req.getRequestURI()));
    }
}
