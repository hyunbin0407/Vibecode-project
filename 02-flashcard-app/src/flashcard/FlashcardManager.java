package flashcard;

import java.util.*;
import java.util.stream.Collectors;

public class FlashcardManager {
    private final List<Flashcard> cards = new ArrayList<>();

    public void add(Flashcard card) {
        cards.add(card);
    }

    public boolean delete(int id) {
        return cards.removeIf(c -> c.getId() == id);
    }

    public Optional<Flashcard> findById(int id) {
        return cards.stream().filter(c -> c.getId() == id).findFirst();
    }

    public List<Flashcard> getAll() {
        return Collections.unmodifiableList(cards);
    }

    public void setAll(List<Flashcard> loaded) {
        cards.clear();
        cards.addAll(loaded);
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    /** 무작위 섞인 사본 반환 */
    public List<Flashcard> getShuffled() {
        List<Flashcard> copy = new ArrayList<>(cards);
        Collections.shuffle(copy);
        return copy;
    }
}
