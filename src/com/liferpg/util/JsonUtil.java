package com.liferpg.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Minimal JSON helper for maps/lists used by Life RPG (no external deps). */
public final class JsonUtil {
    private static final Pattern INT_PAIR = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(-?\\d+)");

    private JsonUtil() {}

    public static String mapToJson(Map<String, Integer> map) {
        if (map == null || map.isEmpty()) return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("\"").append(escape(e.getKey())).append("\":").append(e.getValue());
        }
        sb.append("}");
        return sb.toString();
    }

    public static Map<String, Integer> jsonToIntMap(String json) {
        Map<String, Integer> map = new LinkedHashMap<>();
        if (json == null || json.isBlank() || "{}".equals(json.trim())) return map;
        Matcher m = INT_PAIR.matcher(json);
        while (m.find()) {
            map.put(unescape(m.group(1)), Integer.parseInt(m.group(2)));
        }
        return map;
    }

    public static String listToJson(List<String> list) {
        if (list == null || list.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escape(list.get(i))).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    public static List<String> jsonToStringList(String json) {
        List<String> out = new ArrayList<>();
        if (json == null || json.isBlank() || "[]".equals(json.trim())) return out;
        Pattern p = Pattern.compile("\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(json);
        while (m.find()) {
            out.add(unescape(m.group(1)));
        }
        return out;
    }

    public static String stringToJson(String s) {
        if (s == null) return "\"\"";
        return "\"" + escape(s) + "\"";
    }

    public static String jsonToString(String json) {
        if (json == null || json.isBlank()) return "";
        String t = json.trim();
        if (t.startsWith("\"") && t.endsWith("\"")) {
            return unescape(t.substring(1, t.length() - 1));
        }
        return t;
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescape(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
