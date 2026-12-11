import java.util.*;
import java.util.regex.*;

/** Tiny helper for flat JSON objects, so no external library is needed. */
public class Json {
    private static final Pattern PAIR =
        Pattern.compile("\"(\\w+)\"\\s*:\\s*(?:\"([^\"\\\\]*)\"|(-?[\\w.]+))");

    static Map<String, String> parse(String body) {
        Map<String, String> map = new HashMap<>();
        Matcher m = PAIR.matcher(body);
        while (m.find()) map.put(m.group(1), m.group(2) != null ? m.group(2) : m.group(3));
        return map;
    }

    static String escape(String s) {
        StringBuilder out = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c < 32) out.append(' ');
            else out.append(c);
        }
        return out.toString();
    }
}
