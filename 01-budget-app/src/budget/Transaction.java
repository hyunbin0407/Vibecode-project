package budget;

public class Transaction {
    private static int nextId = 1;

    private final int      id;
    private final String   date;        // yyyy-MM-dd
    private final String   description;
    private final long     amount;
    private final Category category;

    /** 새 항목 추가 (ID 자동 부여) */
    public Transaction(String date, String description, long amount, Category category) {
        this.id          = nextId++;
        this.date        = date;
        this.description = description;
        this.amount      = amount;
        this.category    = category;
    }

    /** 파일 불러오기용 (ID 지정) */
    public Transaction(int id, String date, String description, long amount, Category category) {
        this.id          = id;
        this.date        = date;
        this.description = description;
        this.amount      = amount;
        this.category    = category;
        if (id >= nextId) nextId = id + 1;
    }

    // --- Getters ---
    public int      getId()          { return id; }
    public String   getDate()        { return date; }
    public String   getDescription() { return description; }
    public long     getAmount()      { return amount; }
    public Category getCategory()    { return category; }
    public boolean  isIncome()       { return category.isIncome(); }
    public String   getYearMonth()   { return date.substring(0, 7); }

    // --- CSV ---
    public String toCsv() {
        // 쉼표가 포함된 항목명은 전각 쉼표로 치환
        return id + "," + date + "," + description.replace(",", "，") + "," + amount + "," + category.name();
    }

    public static Transaction fromCsv(String line) {
        String[] p = line.split(",", 5);
        return new Transaction(
            Integer.parseInt(p[0].trim()),
            p[1].trim(),
            p[2].trim().replace("，", ","),
            Long.parseLong(p[3].trim()),
            Category.valueOf(p[4].trim())
        );
    }

    /** nextId 초기화 (setAll 호출 시 사용) */
    public static void resetNextId() { nextId = 1; }
}
