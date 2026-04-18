package flashcard;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class QuizEngine {

    private final Scanner scanner;

    private static final String SEP  = "  " + "─".repeat(60);
    private static final String DSEP = "  " + "═".repeat(60);

    public QuizEngine(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * 퀴즈를 실행합니다.
     * @param cards 출제할 카드 목록 (순서 유지 — 호출 전 셔플 여부 결정)
     * @return 틀린 카드 목록
     */
    public List<Flashcard> runQuiz(List<Flashcard> cards) {
        List<Flashcard> wrong = new ArrayList<>();
        int total   = cards.size();
        int correct = 0;

        System.out.println();
        System.out.println(DSEP);
        System.out.printf("    퀴즈 시작!  총 %d문제%n", total);
        System.out.println("    (단어를 보고 뜻을 입력하세요. 'skip' 입력 시 건너뜁니다.)");
        System.out.println(DSEP);

        for (int i = 0; i < total; i++) {
            Flashcard card = cards.get(i);
            System.out.println();
            System.out.printf("  [%d/%d]  단어: %s%n", i + 1, total, card.getWord());
            if (!card.getExample().isBlank()) {
                System.out.println("         예문: " + card.getExample());
            }
            System.out.print("         뜻  > ");
            String answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("skip")) {
                System.out.println("         → 건너뜀.  정답: " + card.getMeaning());
                wrong.add(card);
                continue;
            }

            if (normalize(answer).equals(normalize(card.getMeaning()))) {
                System.out.println("         ✓ 정답!");
                correct++;
            } else {
                System.out.printf("         ✗ 오답.  정답: %s%n", card.getMeaning());
                wrong.add(card);
            }
        }

        // 결과 요약
        System.out.println();
        System.out.println(DSEP);
        System.out.printf("    결과:  %d / %d  정답  (%.0f%%)%n",
                correct, total, total == 0 ? 0.0 : correct * 100.0 / total);
        System.out.println(DSEP);

        if (!wrong.isEmpty()) {
            System.out.println("    틀린 단어:");
            wrong.forEach(c -> System.out.printf("      - %s  →  %s%n", c.getWord(), c.getMeaning()));
        }

        return wrong;
    }

    /** 대소문자·앞뒤공백 무시 비교용 정규화 */
    private static String normalize(String s) {
        return s.trim().toLowerCase(Locale.ROOT);
    }
}
