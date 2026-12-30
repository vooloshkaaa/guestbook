package sumdu.edu.ua.persistence.jdbc;
import java.nio.charset.StandardCharsets;
public final class DbInit {
    private DbInit() {}
    public static void init() {
        try {
            Class.forName("org.h2.Driver");
            try (var c = Db.get(); var st = c.createStatement();
                 var in = DbInit.class.getClassLoader().getResourceAsStream("schema.sql")) {
                for (String cmd : new String(in.readAllBytes(), StandardCharsets.UTF_8).split(";"))
                    if (!cmd.isBlank()) st.execute(cmd);
            }
        } catch (Exception e) { throw new IllegalStateException("DB schema init failed", e); }
    }
}
