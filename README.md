# Lab 9: Unit Testing with JUnit 5, JaCoCo and TestFX

Submitters: see [SUBMITTERS.md](SUBMITTERS.md). The answers to the lab's tasks are in
[REPORT.md](REPORT.md) (Hebrew).

## What is in the project

| Package | Handout part | Contents |
|---------|--------------|----------|
| `com.example.hellolab` | B, C, Task 2 | `App` with `main` and the TDD `add`; `AppTest` (handout tests + `testMain`) |
| `ac.il.haifa.cs.sweng.HelloTestFX` | D | The `HelloTestFX` example: `primary.fxml`, `PrimaryController.sayHello`, the handout's three TestFX tests |
| `org.openjfx.lab2` | Task 3 | The real Lab 2 login app, copied unchanged from branch `lab2`; `LoginTest` (8 TestFX tests) |
| `org.openjfx.calculator` | Task 3 | A basic calculator (+, -, *, /, clear); `CalculatorTest` (5 JUnit tests) and `CalculatorUiTest` (8 TestFX tests) |

As the handout says, there is no `module-info.java`: the tests run on the class path.

## Requirements

- JDK 21 (Temurin 21 was used), Maven 3.8+.
- JavaFX 21.0.5, JUnit 5.10.2, TestFX 4.0.18, Hamcrest 2.2, JaCoCo 0.8.11 (the handout's
  suggested version for JDK 21), Surefire 3.2.5. Maven downloads them.

## Running the tests

```sh
mvn clean test
```

28 tests run. The TestFX tests run headless with Monocle (`openjfx-monocle`), configured in the
Surefire `systemPropertyVariables`, so no window opens and the real mouse and keyboard are not
used. The robot still clicks and types inside the off-screen JavaFX scene.

Run one class, for example:

```sh
mvn test -Dtest=LoginTest
```

## Coverage (Part C, Task 2)

`mvn test` also writes the JaCoCo report to `target/site/jacoco/index.html`.

- Before Task 2, `com.example.hellolab` is at 63% (4 of 11 instructions missed, `main` not
  tested). Reproduce with:

  ```sh
  mvn clean test -Dtest='com.example.hellolab.AppTest#testAddBasic+testCommutativeness'
  ```

- With `testMain` (`mvn clean test`) it is at 100%.

## Running the apps

`javafx:run` starts the Lab 2 login by default (reads `users.txt` from the project root):

```sh
mvn javafx:run
mvn javafx:run -Dapp.main=org.openjfx.calculator.CalculatorApp
mvn javafx:run -Dapp.main=ac.il.haifa.cs.sweng.HelloTestFX.App
```

Valid login users: `B_Kernighan@mail.com` / `!a01011942`, `hello@world.net` / `01041972^H`,
`thisEmailIsok@wow0123456789.co.il` / `@1234Abcd`.
