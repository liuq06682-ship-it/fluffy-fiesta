# Java DaLeTou Simulator

[![Java CI](https://github.com/liuq06682-ship-it/fluffy-fiesta/actions/workflows/java-ci.yml/badge.svg)](https://github.com/liuq06682-ship-it/fluffy-fiesta/actions/workflows/java-ci.yml)

**语言 / Language:** 简体中文 | English

## 简体中文

一个使用 Java 17 编写的命令行学习项目，通过虚构的 5+2 数字抽取模拟练习 Java 面向对象设计、输入校验、随机数处理、单元测试和持续集成。

### 当前功能

- 手动输入号码：前区 1–35 选择 5 个不重复数字，后区 1–12 选择 2 个不重复数字。
- 随机生成一注模拟号码。
- 随机生成模拟开奖结果，并与输入号码比较。
- 统计本次程序运行期间的选号数、模拟次数和命中数量。
- 对号码数量、范围和重复输入进行校验。
- 使用 JUnit 5 编写自动化单元测试。
- 使用 GitHub Actions 在推送和 Pull Request 时运行构建与测试。

### 环境要求

- JDK 17 或更高版本
- Maven 3.8 或更高版本

### 运行

    mvn test
    mvn package
    mvn exec:java

也可以在 IDE 中运行入口类 tempt.UpgradeDaLeTou。

### 项目结构

    src/main/java/tempt/
      UpgradeDaLeTou.java
      LotteryTicket.java
      LotteryDraw.java
      LotteryService.java
      SessionStatistics.java
    src/test/java/tempt/
      LotteryTicketTest.java
      LotteryServiceTest.java
      SessionStatisticsTest.java
    .github/workflows/java-ci.yml

### 项目原则与边界

这是一个**无现金、无真实投注**的教育模拟器。它不会预测真实开奖结果，不连接彩票销售或开奖服务，不处理真实资金，也不承诺中奖。每次模拟抽取均独立随机，历史结果不能预测未来结果。

### 参与贡献

欢迎通过 Issue 报告问题或提出改进建议。提交 Pull Request 前请先运行 mvn test。详情见 CONTRIBUTING.md。

## English

A Java 17 command-line learning project that simulates a fictional 5+2 number draw. It is designed to practice object-oriented programming, input validation, random generation, unit testing, and continuous integration.

### Features

- Manually enter five unique front numbers (1–35) and two unique back numbers (1–12).
- Generate a random ticket.
- Generate an independent simulated draw and compare it with a ticket.
- Track ticket creation, simulated draws, and match counts for the current session.
- Validate number counts, ranges, and duplicates.
- JUnit 5 unit tests and GitHub Actions CI.

### Run

    mvn test
    mvn package
    mvn exec:java

Requires JDK 17+ and Maven 3.8+.

### Disclaimer

This is an educational simulation only. It does not predict real lottery results, connect to lottery services, sell tickets, handle real money, or promise winnings. Simulated draws are independent random events.

### Contributing

Issues and pull requests are welcome. Run mvn test before submitting a pull request. See CONTRIBUTING.md.


## 新增实验室

本仓库还包含语言翻译、Android 帧率测量和虚拟概率模拟实验，详见 [labs/README.md](labs/README.md)。这些模块独立于原有大乐透 Java 学习项目。
