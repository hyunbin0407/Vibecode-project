package flashcard;

import java.util.*;

/**
 * 내장 단어 뱅크 — 자주 쓰이는 영단어 100개
 * { word, meaning, example }
 */
public class WordBank {

    private static final String[][] WORDS = {
        {"abandon",    "포기하다",       "She decided to abandon the project."},
        {"abundant",   "풍부한",         "Food is abundant in this region."},
        {"acknowledge","인정하다",        "He acknowledged his mistake."},
        {"adapt",      "적응하다",        "Animals adapt to their environment."},
        {"adequate",   "충분한",         "Make sure you get adequate sleep."},
        {"ambiguous",  "모호한",         "The instructions were ambiguous."},
        {"analyze",    "분석하다",        "We need to analyze the data carefully."},
        {"ancient",    "고대의",         "They explored an ancient temple."},
        {"anxious",    "불안한",         "She felt anxious before the exam."},
        {"apparent",   "명백한",         "The solution was apparent to everyone."},
        {"appetite",   "식욕",          "Exercise increases your appetite."},
        {"appreciate", "감사하다",        "I appreciate your help."},
        {"approach",   "접근하다",        "We need a new approach to this problem."},
        {"artificial", "인공적인",        "The lake is artificial."},
        {"assume",     "가정하다",        "Don't assume the worst."},
        {"attitude",   "태도",          "A positive attitude is important."},
        {"authority",  "권위",          "She spoke with authority."},
        {"available",  "이용 가능한",     "Is this seat available?"},
        {"aware",      "인식하는",        "Be aware of your surroundings."},
        {"benefit",    "이익",          "Exercise has many health benefits."},
        {"brief",      "간단한",         "Please give a brief summary."},
        {"brilliant",  "뛰어난",         "She is a brilliant scientist."},
        {"capable",    "할 수 있는",      "He is capable of great things."},
        {"cautious",   "조심스러운",      "Be cautious when driving in rain."},
        {"challenge",  "도전",          "Learning a language is a challenge."},
        {"clarify",    "명확히 하다",     "Please clarify your statement."},
        {"colleague",  "동료",          "She asked her colleague for advice."},
        {"combine",    "결합하다",        "Combine flour and water to make dough."},
        {"compete",    "경쟁하다",        "Athletes compete for gold medals."},
        {"complex",    "복잡한",         "The issue is more complex than it seems."},
        {"concern",    "우려",          "His health is a concern."},
        {"conclude",   "결론 내리다",     "She concluded that the experiment failed."},
        {"confidence", "자신감",         "He answered with confidence."},
        {"confirm",    "확인하다",        "Please confirm your reservation."},
        {"conflict",   "갈등",          "There was a conflict between the teams."},
        {"conscious",  "의식하는",        "She was conscious of being watched."},
        {"contribute", "기여하다",        "Everyone can contribute to the team."},
        {"convince",   "설득하다",        "He tried to convince her to stay."},
        {"cooperate",  "협력하다",        "We must cooperate to succeed."},
        {"creative",   "창의적인",        "She is a very creative designer."},
        {"crucial",    "중요한",         "This is a crucial decision."},
        {"curious",    "호기심 많은",     "Children are naturally curious."},
        {"decline",    "감소하다",        "Sales declined last quarter."},
        {"define",     "정의하다",        "Can you define this word?"},
        {"demonstrate","보여주다",        "He demonstrated the technique."},
        {"depend",     "의존하다",        "Results depend on your effort."},
        {"deserve",    "~할 자격이 있다", "You deserve a break."},
        {"determine",  "결정하다",        "We need to determine the cause."},
        {"develop",    "발전시키다",      "She developed a new skill."},
        {"diverse",    "다양한",         "The city has a diverse population."},
        {"dominant",   "지배적인",        "English is the dominant language here."},
        {"eager",      "열심인",         "She was eager to learn."},
        {"efficient",  "효율적인",        "This method is more efficient."},
        {"eliminate",  "제거하다",        "We must eliminate errors."},
        {"emerge",     "나타나다",        "A solution emerged from the discussion."},
        {"emphasize",  "강조하다",        "He emphasized the importance of honesty."},
        {"encourage",  "격려하다",        "Teachers encourage students to read."},
        {"enhance",    "향상시키다",      "Music can enhance your mood."},
        {"entire",     "전체의",         "She read the entire book in one day."},
        {"establish",  "설립하다",        "They established a new company."},
        {"evaluate",   "평가하다",        "We need to evaluate the results."},
        {"evident",    "명백한",         "It was evident that she was tired."},
        {"evolve",     "진화하다",        "Technology continues to evolve."},
        {"exceed",     "초과하다",        "Sales exceeded our expectations."},
        {"expand",     "확장하다",        "The company plans to expand overseas."},
        {"explore",    "탐험하다",        "We explored the old city."},
        {"expose",     "노출시키다",      "Travel exposes you to new cultures."},
        {"express",    "표현하다",        "Art lets you express your feelings."},
        {"extensive",  "광범위한",        "She has extensive experience."},
        {"flexible",   "유연한",         "A flexible schedule helps productivity."},
        {"focus",      "집중하다",        "Try to focus on one task at a time."},
        {"frequent",   "잦은",          "He makes frequent trips abroad."},
        {"fundamental","근본적인",        "Trust is fundamental in a relationship."},
        {"generate",   "생성하다",        "Solar panels generate electricity."},
        {"genuine",    "진짜의",         "Her smile was genuine."},
        {"global",     "전 세계적인",     "Climate change is a global problem."},
        {"hesitate",   "망설이다",        "Don't hesitate to ask for help."},
        {"identify",   "파악하다",        "Can you identify the problem?"},
        {"immediate",  "즉각적인",        "We need immediate action."},
        {"implement",  "실행하다",        "It's time to implement the plan."},
        {"improve",    "향상시키다",      "Practice will improve your skills."},
        {"indicate",   "나타내다",        "The data indicates a trend."},
        {"influence",  "영향을 미치다",   "Parents influence their children greatly."},
        {"initial",    "처음의",         "The initial results look promising."},
        {"innovative", "혁신적인",        "She proposed an innovative solution."},
        {"inspire",    "영감을 주다",     "Great leaders inspire others."},
        {"interpret",  "해석하다",        "It's hard to interpret this poem."},
        {"maintain",   "유지하다",        "It's important to maintain good health."},
        {"motivation", "동기",          "Her motivation to succeed is strong."},
        {"necessary",  "필요한",         "Sleep is necessary for good health."},
        {"observe",    "관찰하다",        "Scientists observe animal behavior."},
        {"obvious",    "명백한",         "The answer is obvious."},
        {"obtain",     "얻다",          "You need to obtain a license."},
        {"opportunity","기회",          "This is a great opportunity."},
        {"overcome",   "극복하다",        "She overcame many obstacles."},
        {"pattern",    "패턴",          "There is a clear pattern in the data."},
        {"potential",  "잠재력",         "He has great potential."},
        {"predict",    "예측하다",        "It's hard to predict the future."},
        {"preserve",   "보존하다",        "We must preserve the environment."},
    };

    private static final List<String[]> WORD_LIST = Arrays.asList(WORDS);

    /**
     * 단어장에 이미 있는 단어를 제외하고 랜덤으로 n개를 반환합니다.
     * n이 남은 단어 수보다 크면 가능한 만큼만 반환합니다.
     */
    public static List<String[]> pickRandom(int n, Set<String> existingWords) {
        List<String[]> pool = new ArrayList<>();
        for (String[] entry : WORD_LIST) {
            if (!existingWords.contains(entry[0].toLowerCase())) {
                pool.add(entry);
            }
        }
        Collections.shuffle(pool);
        return pool.subList(0, Math.min(n, pool.size()));
    }

    public static int totalSize() {
        return WORDS.length;
    }
}
