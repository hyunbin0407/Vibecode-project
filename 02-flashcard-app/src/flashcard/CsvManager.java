package flashcard;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * CSV 형식:  id,word,meaning,example
 * example 필드는 비어 있어도 됩니다.
 */
public class CsvManager {

    private static final String DEFAULT_FILE = "flashcards.csv";
    private static final String HEADER       = "id,word,meaning,example";

    public static String getDefaultFile() { return DEFAULT_FILE; }

    public static void save(List<Flashcard> cards, String filename) throws IOException {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {
            pw.println(HEADER);
            for (Flashcard c : cards) {
                pw.printf("%d,%s,%s,%s%n",
                        c.getId(),
                        escape(c.getWord()),
                        escape(c.getMeaning()),
                        escape(c.getExample()));
            }
        }
    }

    public static List<Flashcard> load(String filename) throws IOException {
        List<Flashcard> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filename), StandardCharsets.UTF_8))) {
            String line = br.readLine(); // 헤더 건너뜀
            if (line == null) return list;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = parseCsvLine(line);
                if (parts.length < 3) continue;
                int    id      = Integer.parseInt(parts[0].trim());
                String word    = parts[1];
                String meaning = parts[2];
                String example = parts.length > 3 ? parts[3] : "";
                list.add(new Flashcard(id, word, meaning, example));
            }
        }
        return list;
    }

    // ───────────────────────────── CSV 파싱/이스케이프 ──────────────────────

    /** 쉼표·개행·큰따옴표를 포함할 경우 큰따옴표로 감쌉니다. */
    private static String escape(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    /** RFC-4180에 따른 단순 CSV 라인 파싱 */
    private static String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder sb    = new StringBuilder();
        boolean inQuote     = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuote) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQuote = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQuote = true;
                } else if (c == ',') {
                    fields.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        fields.add(sb.toString());
        return fields.toArray(new String[0]);
    }
}
