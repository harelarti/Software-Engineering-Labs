package ac.il.haifa.cs.sweng.HelloTestFX;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class PrimaryController {

    @FXML
    private TextField textField;

    /** Written after the failing test (TDD): the click writes the expected greeting. */
    @FXML
    void sayHello() {
        textField.setText("Hello World");
    }
}
