package flashcard;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FlashcardApp {

    private final Scanner         scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private final FlashcardManager manager = new FlashcardManager();
    private final QuizEngine       quiz    = new QuizEngine(scanner);

    // 마지막 퀴즈에서 틀린 단어 목록 (재시험용)
    private List<Flashcard> lastWrong = new ArrayList<>();

    private static final String SEP  = "  " + "─".repeat(60);
    private static final String DSEP = "  " + "═".repeat(60);

    // ───────────────────────────── 실행 진입점 ───────────────────────────────

    public void run() {
        banner();
        while (true) {
            printMenu();
            String input = scanner.nextLine().trim();
            System.out.println();
            switch (input) {
                case "1" -> addCard();
                case "2" -> deleteCard();
                case "3" -> editCard();
                case "4" -> viewAll();
                case "5" -> startQuiz();
                case "6" -> retryWrong();
                case "7" -> saveFile();
                case "8" -> loadFile();
                case "9" -> addRandomCards();
                case "0" -> { info("이용해주셔서 감사합니다!"); return; }
                default  -> info("잘못된 입력입니다. 다시 선택해주세요.");
            }
            System.out.println();
        }
    }

    // ───────────────────────────── 메뉴 ─────────────────────────────────────

    private void banner() {
        System.out.println(DSEP);
        System.out.println("        단어 암기 플래시 카드  ★  Flashcard Vocab Trainer");
        System.out.println(DSEP);
        System.out.println();
    }

    private void printMenu() {
        System.out.println(SEP);
        System.out.printf("    단어장 (%d개)%n", manager.size());
        System.out.println(SEP);
        System.out.println("      1.  단어 추가");
        System.out.println("      2.  단어 삭제");
        System.out.println("      3.  단어 수정");
        System.out.println("      4.  전체 목록 보기");
        System.out.println("      5.  랜덤 퀴즈 시작");
        System.out.printf ("      6.  틀린 단어만 다시 풀기  (%d개)%n",
                lastWrong.size());
        System.out.println("      7.  CSV 저장");
        System.out.println("      8.  CSV 불러오기");
        System.out.printf ("      9.  랜덤 단어 추가  (내장 단어장 %d개)%n", WordBank.totalSize());
        System.out.println("      0.  종료");
        System.out.println(SEP);
        System.out.print("    입력 > ");
    }

    // ───────────────────────────── 1. 단어 추가 ─────────────────────────────

    private void addCard() {
        title("단어 추가");

        System.out.print("    단어 > ");
        String word = scanner.nextLine().trim();
        if (word.isBlank()) { info("단어를 입력해주세요."); return; }

        System.out.print("    뜻   > ");
        String meaning = scanner.nextLine().trim();
        if (meaning.isBlank()) { info("뜻을 입력해주세요."); return; }

        System.out.print("    예문 (선택, Enter 건너뜀) > ");
        String example = scanner.nextLine().trim();

        manager.add(new Flashcard(word, meaning, example.isBlank() ? "" : example));
        ok(String.format("'%s' 추가 완료!", word));
    }

    // ───────────────────────────── 2. 단어 삭제 ─────────────────────────────

    private void deleteCard() {
        title("단어 삭제");
        if (manager.isEmpty()) { info("단어장이 비어 있습니다."); return; }
        printTable(manager.getAll());

        System.out.print("    삭제할 ID > ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Optional<Flashcard> found = manager.findById(id);
            if (found.isEmpty()) { info("ID " + id + "를 찾을 수 없습니다."); return; }
            System.out.printf("    '%s' 을(를) 삭제합니까? (y/n) > ", found.get().getWord());
            if (!scanner.nextLine().trim().equalsIgnoreCase("y")) { info("취소되었습니다."); return; }
            manager.delete(id);
            // 틀린 목록에서도 제거
            lastWrong.removeIf(c -> c.getId() == id);
            ok("삭제 완료.");
        } catch (NumberFormatException e) {
            info("올바른 ID를 입력해주세요.");
        }
    }

    // ───────────────────────────── 3. 단어 수정 ─────────────────────────────

    private void editCard() {
        title("단어 수정");
        if (manager.isEmpty()) { info("단어장이 비어 있습니다."); return; }
        printTable(manager.getAll());

        System.out.print("    수정할 ID > ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Optional<Flashcard> opt = manager.findById(id);
            if (opt.isEmpty()) { info("ID " + id + "를 찾을 수 없습니다."); return; }
            Flashcard card = opt.get();

            System.out.printf("    단어 (현재: %s, Enter=유지) > ", card.getWord());
            String word = scanner.nextLine().trim();
            if (!word.isBlank()) card.setWord(word);

            System.out.printf("    뜻 (현재: %s, Enter=유지) > ", card.getMeaning());
            String meaning = scanner.nextLine().trim();
            if (!meaning.isBlank()) card.setMeaning(meaning);

            System.out.printf("    예문 (현재: %s, Enter=유지) > ",
                    card.getExample().isBlank() ? "없음" : card.getExample());
            String example = scanner.nextLine().trim();
            if (!example.isBlank()) card.setExample(example);

            ok(String.format("'%s' 수정 완료!", card.getWord()));
        } catch (NumberFormatException e) {
            info("올바른 ID를 입력해주세요.");
        }
    }

    // ───────────────────────────── 4. 전체 목록 ─────────────────────────────

    private void viewAll() {
        title("전체 목록");
        if (manager.isEmpty()) { info("단어장이 비어 있습니다."); return; }
        printTable(manager.getAll());
        info("총 " + manager.size() + "개");
    }

    // ───────────────────────────── 5. 랜덤 퀴즈 ─────────────────────────────

    private void startQuiz() {
        title("랜덤 퀴즈");
        if (manager.isEmpty()) { info("단어장이 비어 있습니다. 먼저 단어를 추가해주세요."); return; }

        List<Flashcard> shuffled = manager.getShuffled();
        lastWrong = quiz.runQuiz(shuffled);

        if (!lastWrong.isEmpty()) {
            System.out.println();
            System.out.print("    지금 바로 틀린 단어만 다시 풀겠습니까? (y/n) > ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                retryWrongInternal();
            }
        } else {
            info("완벽합니다! 모든 단어를 맞혔습니다.");
        }
    }

    // ───────────────────────────── 6. 틀린 단어 재시험 ──────────────────────

    private void retryWrong() {
        title("틀린 단어 재시험");
        if (lastWrong.isEmpty()) {
            info("재시험할 틀린 단어가 없습니다. 먼저 퀴즈를 풀어보세요.");
            return;
        }
        retryWrongInternal();
    }

    private void retryWrongInternal() {
        List<Flashcard> retry = new ArrayList<>(lastWrong);
        Collections.shuffle(retry);
        lastWrong = quiz.runQuiz(retry);

        if (lastWrong.isEmpty()) {
            info("완벽합니다! 틀린 단어를 모두 맞혔습니다.");
        } else {
            info("아직 틀린 단어가 " + lastWrong.size() + "개 남아 있습니다.");
        }
    }

    // ───────────────────────────── 7. CSV 저장 ──────────────────────────────

    private void saveFile() {
        title("CSV 저장");
        if (manager.isEmpty()) { info("저장할 단어가 없습니다."); return; }

        System.out.printf("    파일명 (Enter=%s) > ", CsvManager.getDefaultFile());
        String fn = scanner.nextLine().trim();
        if (fn.isBlank()) fn = CsvManager.getDefaultFile();

        try {
            CsvManager.save(manager.getAll(), fn);
            ok(String.format("'%s' 에 %d개 단어 저장 완료", fn, manager.size()));
        } catch (IOException e) {
            info("저장 실패: " + e.getMessage());
        }
    }

    // ───────────────────────────── 8. CSV 불러오기 ──────────────────────────

    private void loadFile() {
        title("CSV 불러오기");
        System.out.printf("    파일명 (Enter=%s) > ", CsvManager.getDefaultFile());
        String fn = scanner.nextLine().trim();
        if (fn.isBlank()) fn = CsvManager.getDefaultFile();

        try {
            List<Flashcard> loaded = CsvManager.load(fn);
            manager.setAll(loaded);
            lastWrong.clear();
            ok(String.format("'%s' 에서 %d개 단어 불러오기 완료", fn, loaded.size()));
        } catch (FileNotFoundException e) {
            info("파일을 찾을 수 없습니다: " + fn);
        } catch (IOException e) {
            info("불러오기 실패: " + e.getMessage());
        }
    }

    // ───────────────────────────── 9. 랜덤 단어 추가 ────────────────────────

    private void addRandomCards() {
        title("랜덤 단어 추가");

        // 이미 등록된 단어 목록 (중복 방지)
        Set<String> existing = new java.util.HashSet<>();
        for (Flashcard c : manager.getAll()) {
            existing.add(c.getWord().toLowerCase());
        }

        int remaining = WordBank.totalSize() - existing.size();
        if (remaining <= 0) {
            info("내장 단어장의 모든 단어가 이미 추가되어 있습니다.");
            return;
        }

        System.out.printf("    추가할 단어 수 (1~%d) > ", remaining);
        int count;
        try {
            count = Integer.parseInt(scanner.nextLine().trim());
            if (count < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            info("올바른 숫자를 입력해주세요.");
            return;
        }

        List<String[]> picked = WordBank.pickRandom(count, existing);
        for (String[] entry : picked) {
            manager.add(new Flashcard(entry[0], entry[1], entry[2]));
        }
        ok(String.format("%d개 단어 추가 완료!", picked.size()));

        // 추가된 단어 목록 출력
        System.out.println();
        info("추가된 단어:");
        for (String[] entry : picked) {
            System.out.printf("      %-18s %s%n", entry[0], entry[1]);
        }
    }

    // ───────────────────────────── 테이블 출력 ──────────────────────────────

    private void printTable(List<Flashcard> list) {
        System.out.println(SEP);
        System.out.println("  " +
            pr("ID", 4)   + "  " +
            pr("단어", 20) + "  " +
            pr("뜻",   22) + "  " +
            pr("예문",  20));
        System.out.println(SEP);
        for (Flashcard c : list) {
            System.out.println("  " +
                pr(String.valueOf(c.getId()), 4) + "  " +
                pr(c.getWord(),    20)           + "  " +
                pr(c.getMeaning(), 22)           + "  " +
                truncate(c.getExample(), 20));
        }
        System.out.println(SEP);
    }

    // ───────────────────────────── 문자열 유틸 ──────────────────────────────

    private static int dw(String s) {
        int w = 0;
        for (char c : s.toCharArray()) w += (c > 0x7F) ? 2 : 1;
        return w;
    }

    private static String pr(String s, int width) {
        int pad = Math.max(0, width - dw(s));
        return s + " ".repeat(pad);
    }

    private static String truncate(String s, int maxWidth) {
        if (s == null || s.isBlank()) return "";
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

    private void title(String t) {
        System.out.println(SEP);
        info("[ " + t + " ]");
        System.out.println(SEP);
    }
    private void info(String msg) { System.out.println("    " + msg); }
    private void ok(String msg)   { System.out.println("    ✓ " + msg); }
}
