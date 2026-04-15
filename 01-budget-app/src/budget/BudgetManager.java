package budget;

import java.util.*;
import java.util.stream.*;

public class BudgetManager {
    private final List<Transaction> transactions = new ArrayList<>();

    public void add(Transaction t) {
        transactions.add(t);
    }

    public boolean delete(int id) {
        return transactions.removeIf(t -> t.getId() == id);
    }

    public List<Transaction> getAll() {
        return Collections.unmodifiableList(transactions);
    }

    public List<Transaction> getByCategory(Category category) {
        return transactions.stream()
                .filter(t -> t.getCategory() == category)
                .collect(Collectors.toList());
    }

    public List<Transaction> getByYearMonth(String yearMonth) {
        return transactions.stream()
                .filter(t -> t.getYearMonth().equals(yearMonth))
                .collect(Collectors.toList());
    }

    public List<String> getAvailableMonths() {
        return transactions.stream()
                .map(Transaction::getYearMonth)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public long getTotalIncome(List<Transaction> list) {
        return list.stream().filter(Transaction::isIncome).mapToLong(Transaction::getAmount).sum();
    }

    public long getTotalExpense(List<Transaction> list) {
        return list.stream().filter(t -> !t.isIncome()).mapToLong(Transaction::getAmount).sum();
    }

    /** 파일 불러오기 후 전체 교체 */
    public void setAll(List<Transaction> list) {
        Transaction.resetNextId();
        transactions.clear();
        transactions.addAll(list);
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }
}
