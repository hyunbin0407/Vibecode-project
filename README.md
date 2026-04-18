# Vibecode Project

> AI와 함께하는 바이브 코딩(Vibe Coding) 프로젝트 모음

![Java](https://img.shields.io/badge/Java-21+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ_IDEA-000000?style=for-the-badge&logo=intellij-idea&logoColor=white)

---

## 프로젝트 목록

| # | 프로젝트 | 설명 | 상태 |
|---|---------|------|------|
| 01 | [콘솔 가계부 앱](./01-budget-app/) | 항목 추가/삭제/조회, 카테고리·월별 분류, CSV 저장 | ✅ 완료 |
| 02 | [단어 암기 플래시 카드](./02-flashcard-app/) | 단어 추가/삭제/수정, 랜덤 퀴즈, 틀린 단어 재출제, CSV 저장 | ✅ 완료 |

> 새 프로젝트를 추가할 때마다 이 표에 한 줄씩 추가합니다.

---

## 전체 구조

```
Vibecode-project/
├── README.md               ← 지금 여기 (전체 목록)
│
├── 01-budget-app/          콘솔 가계부 앱
│   ├── README.md
│   ├── 01-budget-app.iml
│   └── src/
│       ├── Main.java
│       └── budget/
│
├── 02-flashcard-app/       단어 암기 플래시 카드
│   ├── README.md
│   ├── 02-flashcard-app.iml
│   └── src/
│       ├── Main.java
│       └── flashcard/
│
└── .idea/                  IntelliJ 공통 설정
    └── modules.xml
```

---

## 새 프로젝트 추가 방법

1. 폴더 생성: `XX-project-name/src/`
2. `.iml` 파일 복사 후 이름 변경
3. `.idea/modules.xml` 에 모듈 한 줄 추가
4. `XX-project-name/README.md` 작성
5. 이 파일 목록 표에 행 추가

---

## 개발 일지

| 날짜 | 프로젝트 | 내용 |
|------|---------|------|
| 2026-04-15 | 01-budget-app | 콘솔 가계부 앱 구현 완료 |
| 2026-04-18 | 02-flashcard-app | 단어 암기 플래시 카드 구현 완료 |
