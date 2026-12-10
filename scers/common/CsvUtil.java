package scers.common;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between one line of a CSV file and an array of fields.
 * Fields containing commas or quotes are wrapped in quotes, and new lines
 * are stored as \n so that every record stays on one line.
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    public static String toLine(String... fields) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                line.append(',');
            }
            line.append(encode(fields[i]));
        }
        return line.toString();
    }

    public static String[] parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (c == '"') {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(unescape(current.toString()));
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(unescape(current.toString()));
        return fields.toArray(new String[0]);
    }

    private static String encode(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\\", "\\\\").replace("\r\n", "\\n").replace("\n", "\\n");
        if (escaped.contains(",") || escaped.contains("\"")) {
            return '"' + escaped.replace("\"", "\"\"") + '"';
        }
        return escaped;
    }

    private static String unescape(String value) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(i + 1);
                if (next == 'n') {
                    out.append('\n');
                    i++;
                    continue;
                }
                if (next == '\\') {
                    out.append('\\');
                    i++;
                    continue;
                }
            }
            out.append(c);
        }
        return out.toString();
    }
}
