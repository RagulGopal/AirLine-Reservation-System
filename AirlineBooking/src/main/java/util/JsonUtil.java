package util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Manual JSON serialization utility — no Gson / Jackson dependency.
 * Uses reflection to convert model objects to JSON strings.
 */
public final class JsonUtil {

    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);

    private JsonUtil() {
        // Utility class — prevent instantiation
    }

    // -------------------------------------------------------
    // Serialize a single object to JSON using reflection
    // -------------------------------------------------------
    public static String toJson(Object obj) {
        if (obj == null) return "null";
        if (obj instanceof Map) return mapToJson((Map<?, ?>) obj);
        if (obj instanceof List) return toJsonArray((List<?>) obj);
        if (obj instanceof String) return "\"" + escapeJson(obj.toString()) + "\"";
        if (obj instanceof Number || obj instanceof Boolean) return obj.toString();

        StringBuilder sb = new StringBuilder("{");
        Field[] fields = obj.getClass().getDeclaredFields();
        boolean first = true;
        for (Field field : fields) {
            // Skip synthetic / static fields
            if (field.isSynthetic() || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            try {
                Object value = field.get(obj);
                if (!first) sb.append(",");
                sb.append("\"").append(field.getName()).append("\":");
                sb.append(valueToJson(value));
                first = false;
            } catch (IllegalAccessException e) {
                logger.warn("Cannot access field: {}", field.getName(), e);
            }
        }
        sb.append("}");
        return sb.toString();
    }

    // -------------------------------------------------------
    // Serialize a list of objects to a JSON array
    // -------------------------------------------------------
    public static String toJsonArray(List<?> list) {
        if (list == null || list.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(list.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    // -------------------------------------------------------
    // Standard success response wrapper
    // -------------------------------------------------------
    public static String successResponse(Object data) {
        StringBuilder sb = new StringBuilder("{\"status\":\"success\",\"data\":");
        if (data instanceof String str && !str.startsWith("{") && !str.startsWith("[")) {
            sb.append("\"").append(escapeJson(str)).append("\"");
        } else {
            sb.append(toJson(data));
        }
        sb.append("}");
        return sb.toString();
    }

    // -------------------------------------------------------
    // Standard error response wrapper
    // -------------------------------------------------------
    public static String errorResponse(String message) {
        return "{\"status\":\"error\",\"message\":\"" + escapeJson(message) + "\"}";
    }

    // -------------------------------------------------------
    // Parse JSON body from HttpServletRequest → Map<String, String>
    // -------------------------------------------------------
    public static Map<String, String> parseJsonBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return parseJsonString(sb.toString());
    }

    // -------------------------------------------------------
    // Minimal JSON string parser → flat Map<String, String>
    // -------------------------------------------------------
    public static Map<String, String> parseJsonString(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (json == null || json.isBlank()) return map;

        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length() - 1);

        // State machine parser for key-value pairs
        int i = 0;
        while (i < json.length()) {
            // Skip whitespace and commas
            while (i < json.length() && (json.charAt(i) == ' ' || json.charAt(i) == ',' || json.charAt(i) == '\n' || json.charAt(i) == '\r' || json.charAt(i) == '\t')) i++;
            if (i >= json.length()) break;

            // Parse key
            if (json.charAt(i) != '"') { i++; continue; }
            i++; // skip opening quote
            int keyStart = i;
            while (i < json.length() && json.charAt(i) != '"') i++;
            String key = json.substring(keyStart, i);
            i++; // skip closing quote

            // Skip colon and whitespace
            while (i < json.length() && (json.charAt(i) == ':' || json.charAt(i) == ' ')) i++;
            if (i >= json.length()) break;

            // Parse value
            String value;
            if (json.charAt(i) == '"') {
                // String value
                i++; // skip opening quote
                StringBuilder valBuilder = new StringBuilder();
                while (i < json.length() && json.charAt(i) != '"') {
                    if (json.charAt(i) == '\\' && i + 1 < json.length()) {
                        i++; // skip escape character
                        valBuilder.append(json.charAt(i));
                    } else {
                        valBuilder.append(json.charAt(i));
                    }
                    i++;
                }
                value = valBuilder.toString();
                i++; // skip closing quote
            } else if (json.charAt(i) == 'n' && json.startsWith("null", i)) {
                value = null;
                i += 4;
            } else {
                // Number / boolean
                int valStart = i;
                while (i < json.length() && json.charAt(i) != ',' && json.charAt(i) != '}' && json.charAt(i) != ' ') i++;
                value = json.substring(valStart, i);
            }
            map.put(key, value);
        }
        return map;
    }

    // -------------------------------------------------------
    // Internal: convert a value to its JSON representation
    // -------------------------------------------------------
    private static String valueToJson(Object value) {
        if (value == null) return "null";
        if (value instanceof String) return "\"" + escapeJson(value.toString()) + "\"";
        if (value instanceof LocalDateTime) return "\"" + value.toString() + "\"";
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map) return mapToJson((Map<?, ?>) value);
        if (value instanceof List) return toJsonArray((List<?>) value);
        // Fallback: treat as nested object
        return toJson(value);
    }

    // -------------------------------------------------------
    // Convert a Map to JSON
    // -------------------------------------------------------
    private static String mapToJson(Map<?, ?> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(escapeJson(entry.getKey().toString())).append("\":");
            sb.append(valueToJson(entry.getValue()));
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }

    // -------------------------------------------------------
    // Escape special characters for JSON safety
    // -------------------------------------------------------
    private static String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
