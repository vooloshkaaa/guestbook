package sumdu.edu.ua.core.service;
import sumdu.edu.ua.core.domain.ValidationException;
final class Text {
    static String require(String value, String field, int max) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty() || v.length() > max) throw new ValidationException(field + ": required, max " + max);
        return v;
    }
}
