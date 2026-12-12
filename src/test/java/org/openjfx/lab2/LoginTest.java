package org.openjfx.lab2;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.matcher.control.TextInputControlMatchers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Task 3: TestFX tests of the real Lab 2 login screen (code copied unchanged from branch lab2). */
@ExtendWith(ApplicationExtension.class)
public class LoginTest {

    private static final String ERROR = "user or password do not match";

    @Start
    private void start(Stage stage) throws Exception {
        // Same steps as App.start, without getParameters() (not available inside a test)
        App.users = UserLoader.loadValidUsers(new File("users.txt"));
        stage.setScene(new Scene(FXMLLoader.load(App.class.getResource("login.fxml"))));
        stage.show();
    }

    private void login(FxRobot robot, String user, String password) {
        robot.clickOn("#username").write(user);
        robot.clickOn("#password").write(password);
        robot.clickOn("login");
    }

    @Test
    void screenStartsEmpty(FxRobot robot) {
        verifyThat("#username", TextInputControlMatchers.hasText(""));
        verifyThat("#password", TextInputControlMatchers.hasText(""));
        verifyThat("#errorText", hasText(""));
        verifyThat(".button", hasText("login"));
    }

    @Test
    void validUserSeesWelcome(FxRobot robot) {
        login(robot, "B_Kernighan@mail.com", "!a01011942");
        verifyThat("Welcome!", isVisible());
    }

    @Test
    void secondValidUserSeesWelcome(FxRobot robot) {
        login(robot, "hello@world.net", "01041972^H");
        verifyThat("Welcome!", isVisible());
    }

    @Test
    void wrongPasswordShowsError(FxRobot robot) {
        login(robot, "B_Kernighan@mail.com", "!a01011943");
        verifyThat("#errorText", hasText(ERROR));
    }

    @Test
    void unknownUserShowsError(FxRobot robot) {
        login(robot, "nobody@mail.com", "!a01011942");
        verifyThat("#errorText", hasText(ERROR));
    }

    /** Lines that failed Lab 1 validation in users.txt are not loaded, so they cannot log in. */
    @Test
    void invalidUserFromFileIsRejected(FxRobot robot) {
        login(robot, "passwordTooShort@mail.ru", "123");
        verifyThat("#errorText", hasText(ERROR));
    }

    @Test
    void emptyFieldsShowError(FxRobot robot) {
        robot.clickOn("login");
        verifyThat("#errorText", hasText(ERROR));
    }

    /** Username spaces are trimmed by the controller. */
    @Test
    void usernameIsTrimmed(FxRobot robot) {
        login(robot, "  hello@world.net  ", "01041972^H");
        verifyThat("Welcome!", isVisible());
    }
}
