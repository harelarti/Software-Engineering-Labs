package org.openjfx.calculator;

import java.util.function.DoubleBinaryOperator;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Controller of calculator.fxml: reads both fields and shows the result or an error. */
public class CalculatorController {

    private final Calculator calculator = new Calculator();

    @FXML
    private TextField first;

    @FXML
    private TextField second;

    @FXML
    private Label result;

    @FXML
    void onAdd() {
        calculate(calculator::add);
    }

    @FXML
    void onSubtract() {
        calculate(calculator::subtract);
    }

    @FXML
    void onMultiply() {
        calculate(calculator::multiply);
    }

    @FXML
    void onDivide() {
        calculate(calculator::divide);
    }

    @FXML
    void onClear() {
        first.clear();
        second.clear();
        result.setText("");
    }

    private void calculate(DoubleBinaryOperator operation) {
        double a;
        double b;
        try {
            a = Double.parseDouble(first.getText().trim());
            b = Double.parseDouble(second.getText().trim());
        } catch (NumberFormatException e) {
            result.setText("Please enter two numbers");
            return;
        }
        try {
            result.setText(format(operation.applyAsDouble(a, b)));
        } catch (ArithmeticException e) {
            result.setText(e.getMessage());
        }
    }

    /** Whole numbers are shown without ".0" (7 instead of 7.0). */
    static String format(double value) {
        return value == Math.rint(value) && !Double.isInfinite(value)
                ? String.valueOf((long) value)
                : String.valueOf(value);
    }
}
