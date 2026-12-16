# Java DaLeTou Simulator

A Java 17 console application for learning object-oriented programming through a **fictional, no-money lottery simulation**.

## Features

- Create a ticket by entering five distinct front numbers (1–35) and two distinct back numbers (1–12).
- Generate a random ticket.
- Generate a simulated draw and compare it with a ticket.
- Track simulated tickets, match counts, and session statistics.
- Input validation and a simple menu-driven interface.

## Important

This is an educational simulator. It does not predict real lottery results, connect to any lottery provider, sell tickets, or handle real money. Every draw is generated randomly and each draw is independent.

## Requirements

- Java 17 or later
- Maven 3.8 or later

## Run

```bash
mvn package
mvn exec:java
```

Alternatively, compile and run from an IDE by executing `tempt.UpgradeDaLeTou`.

## Project layout

- `src/main/java/tempt/UpgradeDaLeTou.java` — console menu and application entry point
- `src/main/java/tempt/LotteryTicket.java` — ticket model and validation
- `src/main/java/tempt/LotteryDraw.java` — simulated draw model
- `src/main/java/tempt/LotteryService.java` — random generation and matching
- `src/main/java/tempt/SessionStatistics.java` — session counters

## Development status

Initial learning-project implementation. Contributions and issue reports are welcome.
