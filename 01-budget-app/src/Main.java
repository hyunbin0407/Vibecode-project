import budget.BudgetApp;
import java.io.PrintStream;

public class Main {
    public static void main(String[] args) throws Exception {
        // 한글 출력을 위한 UTF-8 설정
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        new BudgetApp().run();
    }
}
