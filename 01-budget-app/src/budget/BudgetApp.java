package budget;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.stream.*;

public class BudgetApp {

    private final Scanner      scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private final BudgetManager manager = new BudgetManager();

    private static final String SEP  = "  " + "─".repeat(70);
    private static final String DSEP = "  " + "═".repeat(70);

    // ───────────────────────────── 실행 진입점 ─────────────────────────────

    public void run() {
        banner();
        while (true) {
            printMenu();
            String input = scanner.nextLine().trim();
            System.out.println();
            switch (input) {
                case "1" -> addTransaction();
                case "2" -> deleteTransaction();
                case "3" -> viewAll();
                case "4" -> viewByCategory();
                case "5" -> viewMonthlySummary();
                case "6" -> saveFile();
                case "7" -> loadFile();
                case "0" -> { info("이용해주셔서 감사합니다!"); return; }
                default  -> info("잘못된 입력입니다. 다시 선택해주세요.");
            }
            System.out.println();
        }
    }

    // ───────────────────────────── 메뉴 출력 ─────────────────────────────

    private void banner() {
        System.out.println(DSEP);
        System.out.println("         콘솔 가계부 앱  ★  Console Budget Book");
        System.out.println(DSEP);
        System.out.println();
    }

    private void printMenu() {
        System.out.println(SEP);
        System.out.println("    ▶  메뉴 선택");
        System.out.println(SEP);
        System.out.println("      1.  항목 추가");
        System.out.println("      2.  항목 삭제");
        System.out.println("      3.  전체 조회");
        System.out.println("      4.  카테고리별 조회");
        System.out.println("      5.  월별 합계 및 잔액");
        System.out.println("      6.  파일 저장");
        System.out.println("      7.  파일 불러오기");
        System.out.println("      0.  종료");
        System.out.println(SEP);
        System.out.print("    입력 > ");
    }

    // ───────────────────────────── 1. 항목 추가 ─────────────────────────────

    private void addTransaction() {
        title("항목 추가");

        System.out.print("    구분 (1.수입 / 2.지출) > ");
        boolean isIncome = scanner.nextLine().trim().equals("1");

        Category[] cats = isIncome ? Category.getIncomeCategories() : Category.getExpenseCategories();
        System.out.println("    카테고리:");
        for (int i = 0; i < cats.length; i++) {
            System.out.printf("      %d. %s%n", i + 1, cats[i].getDisplayName());
        }
        System.out.print("    선택 > ");
        int ci;
        try {
            ci = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (ci < 0 || ci >= cats.length) throw new NumberFormatException();
        } catch (NumberFormatException e) { info("잘못된 카테고리 번호입니다."); return; }
        Category cat = cats[ci];

        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        System.out.printf("    날짜 (yyyy-MM-dd, Enter=%s) > ", today);
        String dateIn = scanner.nextLine().trim();
        if (dateIn.isBlank()) dateIn = today;
        try {
            LocalDate.parse(dateIn);
        } catch (DateTimeParseException e) { info("날짜 형식 오류 (yyyy-MM-dd)."); return; }

        System.out.print("    항목명 > ");
        String desc = scanner.nextLine().trim();
        if (desc.isBlank()) { info("항목명을 입력해주세요."); return; }

        System.out.print("    금액 (원) > ");
        long amount;
        try {
            amount = Long.parseLong(scanner.nextLine().trim().replaceAll("[,원\\s]", ""));
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) { info("올바른 금액을 입력해주세요."); return; }

        manager.add(new Transaction(dateIn, desc, amount, cat));
        ok(String.format("[%s] %s  %,d원  추가 완료!", cat.getDisplayName(), desc, amount));
    }

    // ───────────────────────────── 2. 항목 삭제 ─────────────────────────────

    private void deleteTransaction() {
        title("항목 삭제");
        List<Transaction> all = manager.getAll();
        if (all.isEmpty()) { info("등록된 항목이 없습니다."); return; }
        printTable(all);
        System.out.print("    삭제할 항목 ID > ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (manager.delete(id)) ok("ID " + id + " 항목이 삭제되었습니다.");
            else info("ID " + id + " 항목을 찾을 수 없습니다.");
        } catch (NumberFormatException e) { info("올바른 ID를 입력해주세요."); }
    }

    // ───────────────────────────── 3. 전체 조회 ─────────────────────────────

    private void viewAll() {
        title("전체 조회");
        List<Transaction> all = manager.getAll();
        if (all.isEmpty()) { info("등록된 항목이 없습니다."); return; }
        printTable(all);
        printTotals(all);
    }

    // ───────────────────────────── 4. 카테고리별 조회 ─────────────────────────

    private void viewByCategory() {
        title("카테고리별 조회");
        System.out.print("    구분 (1.수입 / 2.지출) > ");
        boolean isIncome = scanner.nextLine().trim().equals("1");
        Category[] cats = isIncome ? Category.getIncomeCategories() : Category.getExpenseCategories();

        System.out.println("    카테고리:");
        for (int i = 0; i < cats.length; i++) {
            System.out.printf("      %d. %s%n", i + 1, cats[i].getDisplayName());
        }
        System.out.print("    선택 > ");
        int ci;
        try {
            ci = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (ci < 0 || ci >= cats.length) throw new NumberFormatException();
        } catch (NumberFormatException e) { info("잘못된 입력입니다."); return; }

        Category cat = cats[ci];
        List<Transaction> list = manager.getByCategory(cat);

        System.out.println();
        info("─── " + cat.getDisplayName() + " 내역 ───");
        if (list.isEmpty()) { info("해당 카테고리 항목이 없습니다."); return; }
        printTable(list);
        printTotals(list);
    }

    // ───────────────────────────── 5. 월별 합계 및 잔액 ──────────────────────

    private void viewMonthlySummary() {
        title("월별 합계 및 잔액");
        List<String> months = manager.getAvailableMonths();
        if (months.isEmpty()) { info("등록된 항목이 없습니다."); return; }

        info("조회 가능한 월:");
        for (int i = 0; i < months.size(); i++) {
            System.out.printf("      %d. %s%n", i + 1, months.get(i));
        }
        System.out.print("    선택 > ");
        int mi;
        try {
            mi = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (mi < 0 || mi >= months.size()) throw new NumberFormatException();
        } catch (NumberFormatException e) { info("잘못된 입력입니다."); return; }

        String ym      = months.get(mi);
        String[] parts = ym.split("-");
        List<Transaction> monthly = manager.getByYearMonth(ym);

        System.out.println();
        System.out.println(DSEP);
        System.out.printf("       %s년 %s월  가계부 요약%n", parts[0], parts[1]);
        System.out.println(DSEP);

        long totalIncome  = printCategoryGroup("수  입", Category.getIncomeCategories(), monthly);
        System.out.println();
        long totalExpense = printCategoryGroup("지  출", Category.getExpenseCategories(), monthly);
        System.out.println();

        long   balance  = totalIncome - totalExpense;
        String balStr   = (balance >= 0 ? "+" : "") + String.format("%,d원", balance);

        System.out.println(DSEP);
        System.out.printf("    %s  %s%n", pr("잔    액", 14), pl(balStr, 20));
        System.out.println(DSEP);

        System.out.println();
        info("상세 내역:");
        printTable(monthly);
    }

    /** 카테고리 그룹(수입/지출) 한 블록 출력, 합계 반환 */
    private long printCategoryGroup(String groupTitle, Category[] cats, List<Transaction> monthly) {
        info("[ " + groupTitle + " ]");
        System.out.println(SEP);
        long total = 0;
        for (Category c : cats) {
            long sum = monthly.stream()
                    .filter(t -> t.getCategory() == c)
                    .mapToLong(Transaction::getAmount).sum();
            if (sum > 0) {
                System.out.printf("    %s  %s%n", pr(c.getDisplayName(), 14), pl(String.format("%,d원", sum), 20));
                total += sum;
            }
        }
        if (total == 0) info("  내역 없음");
        System.out.println(SEP);
        String label = groupTitle.replace("  ", "") + " 합계";
        System.out.printf("    %s  %s%n", pr(label, 14), pl(String.format("%,d원", total), 20));
        return total;
    }

    // ───────────────────────────── 6. 파일 저장 ─────────────────────────────

    private void saveFile() {
        title("파일 저장");
        System.out.printf("    파일명 (Enter=%s) > ", FileManager.getDefaultFile());
        String fn = scanner.nextLine().trim();
        if (fn.isBlank()) fn = FileManager.getDefaultFile();
        try {
            FileManager.save(manager.getTransactions(), fn);
            ok(String.format("'%s' 에 %d개 항목 저장 완료", fn, manager.getTransactions().size()));
        } catch (IOException e) {
            info("저장 실패: " + e.getMessage());
        }
    }

    // ───────────────────────────── 7. 파일 불러오기 ──────────────────────────

    private void loadFile() {
        title("파일 불러오기");
        System.out.printf("    파일명 (Enter=%s) > ", FileManager.getDefaultFile());
        String fn = scanner.nextLine().trim();
        if (fn.isBlank()) fn = FileManager.getDefaultFile();
        try {
            List<Transaction> loaded = FileManager.load(fn);
            manager.setAll(loaded);
            ok(String.format("'%s' 에서 %d개 항목 불러오기 완료", fn, loaded.size()));
        } catch (FileNotFoundException e) {
            info("파일을 찾을 수 없습니다: " + fn);
        } catch (IOException e) {
            info("불러오기 실패: " + e.getMessage());
        }
    }

    // ───────────────────────────── 테이블 출력 ───────────────────────────────

    /**
     * 트랜잭션 목록을 표 형태로 출력합니다.
     * 열 구성: ID(4) | 날짜(10) | 항목명(20) | 카테고리(12) | 금액(16, 우정렬) | 구분(4)
     */
    private void printTable(List<Transaction> list) {
        System.out.println(SEP);
        System.out.println("  " +
            pr("ID", 4)     + "  " +
            pr("날짜", 10)   + "  " +
            pr("항목명", 20)  + "  " +
            pr("카테고리", 12) + "  " +
            pl("금액", 16)   + "  " +
            "구분");
        System.out.println(SEP);

        for (Transaction t : list) {
            String desc = truncate(t.getDescription(), 20);
            String amtStr = String.format("%,d원", t.getAmount());
            System.out.println("  " +
                pr(String.valueOf(t.getId()), 4) + "  " +
                pr(t.getDate(), 10)              + "  " +
                pr(desc, 20)                     + "  " +
                pr(t.getCategory().getDisplayName(), 12) + "  " +
                pl(amtStr, 16)                   + "  " +
                (t.isIncome() ? "수입" : "지출"));
        }
        System.out.println(SEP);
    }

    private void printTotals(List<Transaction> list) {
        long inc = manager.getTotalIncome(list);
        long exp = manager.getTotalExpense(list);
        long bal = inc - exp;
        String balStr = (bal >= 0 ? "+" : "") + String.format("%,d", bal) + "원";
        System.out.printf("    수입 %,d원  |  지출 %,d원  |  잔액 %s%n", inc, exp, balStr);
    }

    // ───────────────────────────── 문자열 유틸 ───────────────────────────────

    /** 표시 너비 계산 (한글/전각 = 2, ASCII = 1) */
    private static int dw(String s) {
        int w = 0;
        for (char c : s.toCharArray()) w += (c > 0x7F) ? 2 : 1;
        return w;
    }

    /** 오른쪽 패딩 */
    private static String pr(String s, int width) {
        int pad = Math.max(0, width - dw(s));
        return s + " ".repeat(pad);
    }

    /** 왼쪽 패딩 (우정렬) */
    private static String pl(String s, int width) {
        int pad = Math.max(0, width - dw(s));
        return " ".repeat(pad) + s;
    }

    /** 표시 너비 초과 시 ".." 로 말줄임 */
    private static String truncate(String s, int maxWidth) {
        int w = 0;
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            int cw = (c > 0x7F) ? 2 : 1;
            if (w + cw > maxWidth - 2) { sb.append(".."); return sb.toString(); }
            sb.append(c);
            w += cw;
        }
        return sb.toString();
    }

    // ───────────────────────────── 메시지 출력 ───────────────────────────────

    private void title(String t) {
        System.out.println(SEP);
        info("[ " + t + " ]");
        System.out.println(SEP);
    }
    private void info(String msg) { System.out.println("    " + msg); }
    private void ok(String msg)   { System.out.println("    ✓ " + msg); }
}
