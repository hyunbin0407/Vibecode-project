package budget;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FileManager {
    private static final String DEFAULT_FILE = "budget_data.csv";

    public static void save(List<Transaction> transactions, String filename) throws IOException {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(filename), StandardCharsets.UTF_8))) {
            pw.println("# 콘솔 가계부 데이터 파일");
            pw.println("# id,date,description,amount,category");
            for (Transaction t : transactions) {
                pw.println(t.toCsv());
            }
        }
    }

    public static List<Transaction> load(String filename) throws IOException {
        List<Transaction> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filename), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                try {
                    list.add(Transaction.fromCsv(line));
                } catch (Exception e) {
                    System.err.println("    [경고] 잘못된 데이터 형식 (건너뜀): " + line);
                }
            }
        }
        return list;
    }

    public static String getDefaultFile() { return DEFAULT_FILE; }
}
