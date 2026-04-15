package budget;

public enum Category {
    // 수입
    SALARY("급여", true),
    ALLOWANCE("용돈", true),
    OTHER_INCOME("기타수입", true),
    // 지출
    FOOD("식비", false),
    TRANSPORT("교통비", false),
    SHOPPING("쇼핑", false),
    MEDICAL("의료/건강", false),
    CULTURE("문화/여가", false),
    EDUCATION("교육", false),
    HOUSING("주거/공과금", false),
    OTHER("기타지출", false);

    private final String displayName;
    private final boolean income;

    Category(String displayName, boolean income) {
        this.displayName = displayName;
        this.income = income;
    }

    public String getDisplayName() { return displayName; }
    public boolean isIncome()      { return income; }

    public static Category[] getIncomeCategories() {
        return new Category[]{SALARY, ALLOWANCE, OTHER_INCOME};
    }

    public static Category[] getExpenseCategories() {
        return new Category[]{FOOD, TRANSPORT, SHOPPING, MEDICAL, CULTURE, EDUCATION, HOUSING, OTHER};
    }
}
