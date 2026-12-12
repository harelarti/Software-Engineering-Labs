package org.openjfx.calculator;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.matcher.control.TextInputControlMatchers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Task 3: TestFX tests of the calculator screen. */
@ExtendWith(ApplicationExtension.class)
public class CalculatorUiTest {

    @Start
    private void start(Stage stage) throws Exception {
        stage.setScene(new Scene(FXMLLoader.load(CalculatorApp.class.getResource("calculator.fxml"))));
        stage.show();
    }

    /** Types both numbers into the fields and clicks the operation button. */
    private void calculate(FxRobot robot, String a, String b, String button) {
        robot.clickOn("#first").write(a);
        robot.clickOn("#second").write(b);
        robot.clickOn(button);
    }

    @Test
    void screenStartsEmpty(FxRobot robot) {
        verifyThat("#first", TextInputControlMatchers.hasText(""));
        verifyThat("#second", TextInputControlMatchers.hasText(""));
        verifyThat("#result", hasText(""));
        verifyThat("#add", hasText("+"));
    }

    @Test
    void addTwoNumbers(FxRobot robot) {
        calculate(robot, "2", "5", "#add");
        verifyThat("#result", hasText("7"));
    }

    @Test
    void subtractToNegative(FxRobot robot) {
        calculate(robot, "2", "5", "#subtract");
        verifyThat("#result", hasText("-3"));
    }

    @Test
    void multiplyTwoNumbers(FxRobot robot) {
        calculate(robot, "4", "2.5", "#multiply");
        verifyThat("#result", hasText("10"));
    }

    @Test
    void divideWithFraction(FxRobot robot) {
        calculate(robot, "5", "2", "#divide");
        verifyThat("#result", hasText("2.5"));
    }

    @Test
    void divideByZeroShowsError(FxRobot robot) {
        calculate(robot, "5", "0", "#divide");
        verifyThat("#result", hasText("Cannot divide by zero"));
    }

    @Test
    void lettersShowError(FxRobot robot) {
        calculate(robot, "abc", "1", "#add");
        verifyThat("#result", hasText("Please enter two numbers"));
    }

    @Test
    void clearEmptiesTheScreen(FxRobot robot) {
        calculate(robot, "2", "5", "#add");
        verifyThat("#result", hasText("7"));
        robot.clickOn("#clear");
        verifyThat("#second", TextInputControlMatchers.hasText(""));
        verifyThat("#first", TextInputControlMatchers.hasText(""));
        verifyThat("#result", hasText(""));
    }
}
