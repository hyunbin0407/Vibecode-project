package flashcard;

public class Flashcard {
    private static int nextId = 1;

    private final int id;
    private String word;
    private String meaning;
    private String example; // 예문 (선택)

    public Flashcard(String word, String meaning, String example) {
        this.id      = nextId++;
        this.word    = word;
        this.meaning = meaning;
        this.example = example == null ? "" : example;
    }

    // CSV 복원용 (ID 지정)
    public Flashcard(int id, String word, String meaning, String example) {
        this.id      = id;
        this.word    = word;
        this.meaning = meaning;
        this.example = example == null ? "" : example;
        if (id >= nextId) nextId = id + 1;
    }

    public static void resetId(int startFrom) { nextId = startFrom; }

    public int    getId()      { return id; }
    public String getWord()    { return word; }
    public String getMeaning() { return meaning; }
    public String getExample() { return example; }

    public void setWord(String word)       { this.word    = word; }
    public void setMeaning(String meaning) { this.meaning = meaning; }
    public void setExample(String example) { this.example = example == null ? "" : example; }

    @Override
    public String toString() {
        return String.format("Flashcard{id=%d, word='%s', meaning='%s'}", id, word, meaning);
    }
}
