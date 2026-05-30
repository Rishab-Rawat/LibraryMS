# Library Management System

This is a library management system project. Demonstrates OOP principles, SOLID design, design patterns (Observer, Factory, Strategy), clean  architecture, and extensible service design.

---

## Features

| Module | Operations |
|---|---|
| **Book Management** | Add, remove, update books; search by title / author / ISBN |
| **Patron Management** | Add Regular & Premium patrons; update info; track borrow history |
| **Lending** | Checkout (configurable loan period), return, overdue tracking |
| **Inventory** | Track available vs. borrowed books in real time |
| **Reservations** | Reserve checked-out books; auto-notify on return |
| **Multi-Branch** | Assign books to branches; transfer between branches |
| **Recommendations** | Author-based recommendation engine (pluggable strategy) |
| **Notifications** | Observer-driven event notifications (checkout, return, reservation fulfilled) |
| **Logging** | `java.util.logging` to console + `library.log` file |

---

## Design Patterns Used

| Pattern | Where | Why |
|---|---|---|
| **Observer** | `LendingService` → `NotificationObserver` | Decouples event emission from notification delivery; easy to add new listeners (SMS, push) |
| **Factory** | `PatronFactory` | Centralises patron creation; caller doesn't need to know which subclass to instantiate |
| **Strategy** | `SearchStrategy`, `RecommendationStrategy` | Swap search/recommendation algorithms at runtime without changing service code |
| **Singleton** | `LibraryLogger` | One logger instance throughout the application |

---

## SOLID Principles Applied

| Principle | How |
|---|---|
| **S — Single Responsibility** | Each class has one job: `BookRepository` stores books, `LendingService` manages lending, `LibraryLogger` handles logging |
| **O — Open/Closed** | New search or recommendation strategies can be added without modifying existing services |
| **L — Liskov Substitution** | `RegularPatron` and `PremiumPatron` are fully substitutable for `Patron` |
| **I — Interface Segregation** | `LibraryObserver` and `LibraryEventPublisher` are separate focused interfaces |
| **D — Dependency Inversion** | Services depend on repository abstractions and strategy interfaces, not concrete implementations |

---

## Class Diagram

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          MODEL LAYER                                    │
│                                                                         │
│   ┌──────────┐          ┌──────────────┐       ┌───────────────────┐   │
│   │  Person  │◄─extends─│   Patron     │◄──────│  LendingRecord    │   │
│   │──────────│          │──────────────│  has  │───────────────────│   │
│   │ id       │          │ patronId     │  many │ recordId          │   │
│   │ firstName│          │ name         │       │ patronId          │   │
│   │ lastName │          │ email        │       │ isbn              │   │
│   │ email    │          │ phone        │       │ checkoutDate      │   │
│   └──────────┘          │ history[]    │       │ dueDate           │   │
│        ▲                │ reservations │       │ returnDate        │   │
│        │                └──────────────┘       └───────────────────┘   │
│  ┌─────┴──────┐  ┌──────────────┐                                       │
│  │RegularPatron│  │PremiumPatron│                                        │
│  │─────────────│  │─────────────│  limit=15                             │
│  │ limit=5     │  │             │                                        │
│  └─────────────┘  └─────────────┘                                        │
│                                                                         │
│   ┌──────────────┐    ┌───────────────┐    ┌───────────────────┐        │
│   │    Book      │    │  Reservation  │    │     Branch        │        │
│   │──────────────│    │───────────────│    │───────────────────│        │
│   │ isbn         │    │ reservationId │    │ branchId          │        │
│   │ title        │    │ patronId      │    │ name              │        │
│   │ author       │    │ isbn          │    │ address           │        │
│   │ year         │    │ date          │    │ bookIsbns[]       │        │
│   │ status       │    │ status        │    └───────────────────┘        │
│   │ branchId     │    └───────────────┘                                  │
│   └──────────────┘                                                       │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                        REPOSITORY LAYER                                 │
│                                                                         │
│  BookRepository   PatronRepository   LendingRepository                  │
│  BranchRepository ReservationRepository                                 │
│  (all use Map<String, T> for O(1) lookup)                               │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                         SERVICE LAYER                                   │
│                                                                         │
│  ┌──────────────┐  ┌───────────────┐  ┌────────────────────────────┐   │
│  │ BookService  │  │ PatronService │  │      LendingService        │   │
│  │──────────────│  │───────────────│  │────────────────────────────│   │
│  │ +addBook()   │  │ +addPatron()  │  │ implements EventPublisher  │   │
│  │ +search()    │  │ +getPatron()  │  │ +checkoutBook()            │   │
│  │ uses:        │  │ uses:         │  │ +returnBook()              │   │
│  │ SearchStrategy│  │ PatronFactory │  │ +reserveBook()             │   │
│  └──────────────┘  └───────────────┘  │ notifies: Observer[]       │   │
│                                        └────────────────────────────┘   │
│  ┌──────────────────┐  ┌───────────────────────────────────────────┐   │
│  │  BranchService   │  │        RecommendationService               │   │
│  │──────────────────│  │────────────────────────────────────────── │   │
│  │ +addBranch()     │  │ uses: RecommendationStrategy               │   │
│  │ +transferBook()  │  │ +recommend()                               │   │
│  └──────────────────┘  └───────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                      DESIGN PATTERN LAYER                               │
│                                                                         │
│  OBSERVER                       STRATEGY                                │
│  ┌────────────────────┐         ┌──────────────────┐                    │
│  │ LibraryObserver    │         │  SearchStrategy  │                    │
│  │ «interface»        │         │  «interface»     │                    │
│  └────────────────────┘         └──────────────────┘                    │
│           ▲                       ▲      ▲      ▲                        │
│  ┌────────────────────┐     ByTitle  ByAuthor  ByIsbn                   │
│  │NotificationObserver│                                                  │
│  └────────────────────┘         ┌────────────────────────┐              │
│                                  │ RecommendationStrategy │              │
│  FACTORY                         │  «interface»           │              │
│  ┌────────────────────┐         └────────────────────────┘              │
│  │  PatronFactory     │                    ▲                             │
│  │ +createPatron()    │         AuthorBasedRecommendation                │
│  └────────────────────┘                                                  │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Project Structure

```
LibraryMS/
└── src/
    └── com/library/
        ├── Main.java                         ← Entry point & demo
        ├── model/
        │   ├── Book.java
        │   ├── Person.java
        │   ├── Patron.java                   ← Abstract base
        │   ├── RegularPatron.java
        │   ├── PremiumPatron.java
        │   ├── LendingRecord.java
        │   ├── Reservation.java
        │   └── Branch.java
        ├── repository/
        │   ├── BookRepository.java
        │   ├── PatronRepository.java
        │   ├── LendingRepository.java
        │   ├── ReservationRepository.java
        │   └── BranchRepository.java
        ├── service/
        │   ├── BookService.java
        │   ├── PatronService.java
        │   ├── LendingService.java
        │   ├── BranchService.java
        │   └── RecommendationService.java
        ├── factory/
        │   └── PatronFactory.java
        ├── observer/
        │   ├── LibraryObserver.java
        │   ├── LibraryEventPublisher.java
        │   └── NotificationObserver.java
        ├── strategy/
        │   ├── SearchStrategy.java
        │   ├── SearchByTitle.java
        │   ├── SearchByAuthor.java
        │   ├── SearchByIsbn.java
        │   ├── RecommendationStrategy.java
        │   └── AuthorBasedRecommendation.java
        ├── exception/
        │   ├── BookNotFoundException.java
        │   ├── PatronNotFoundException.java
        │   ├── BookNotAvailableException.java
        │   ├── BorrowLimitExceededException.java
        │   └── BranchNotFoundException.java
        └── logging/
            └── LibraryLogger.java
```

---

## How to Compile and Run



### Terminal

```bash
# From LibraryMS/ root
mkdir -p out
find src -name "*.java" | xargs javac -d out
java -cp out com.library.Main
```

### Windows (Command Prompt)

```cmd
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out com.library.Main
```


---

## OOP Concepts Demonstrated

| Concept | Example |
|---|---|
| **Encapsulation** | All model fields are `private` with controlled getters/setters |
| **Inheritance** | `RegularPatron`, `PremiumPatron` extend abstract `Patron` |
| **Abstraction** | `Patron` is abstract; `SearchStrategy` and `RecommendationStrategy` are interfaces |
| **Polymorphism** | `getMaxBorrowLimit()` behaves differently for Regular vs Premium; any `SearchStrategy` works in `BookService` |

---


