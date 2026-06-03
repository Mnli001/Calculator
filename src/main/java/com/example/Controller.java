package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

public class Controller {

    @FXML
    private TextField txt_result;

    private double number1 = 0;
    private String operator = "";
    private boolean isStartNumber = true;

    @FXML
    void onBracketClick(ActionEvent event) {
        Button button = (Button) event.getSource();
        String bracket = button.getText();
        String text = txt_result.getText();

        if (text.equals("Алдаа")) {
            txt_result.clear();
            text = "";
        }

        if (bracket.equals("(")) {
            if (text.isEmpty() || text.equals("0") || isStartNumber) {
                txt_result.setText("(");
            } else {
                txt_result.appendText("(");
            }
            isStartNumber = false;
        }

        if (bracket.equals(")")) {
            txt_result.appendText(")");
            isStartNumber = false;
        }
    }

    @FXML
    void onClearClick(ActionEvent event) {
        txt_result.clear();
        number1 = 0;
        operator = "";
        isStartNumber = true;
    }

    @FXML
    void onDegreeClick(ActionEvent event) {
        String text = txt_result.getText();

        if (!text.isEmpty() && !text.equals("Алдаа")) {
            try {
                double number = calculate(text);
                number = number * number;
                txt_result.setText(String.valueOf(number));
                isStartNumber = true;
            } catch (Exception e) {
                txt_result.setText("Алдаа");
                isStartNumber = true;
            }
        }
    }

    @FXML
    void onDeleteClick(ActionEvent event) {
        String text = txt_result.getText();

        if (!text.isEmpty() && !text.equals("Алдаа")) {
            txt_result.setText(text.substring(0, text.length() - 1));
        } else {
            txt_result.clear();
        }

        if (txt_result.getText().isEmpty()) {
            isStartNumber = true;
        }
    }

    @FXML
    void onEqualClick(ActionEvent event) {
        String text = txt_result.getText();

        if (text.isEmpty() || text.equals("Алдаа")) {
            return;
        }

        try {
            double result = calculate(text);
            txt_result.setText(String.valueOf(result));
            isStartNumber = true;
        } catch (Exception e) {
            txt_result.setText("Алдаа");
            isStartNumber = true;
        }
    }

    @FXML
    void onNumberClick(ActionEvent event) {
        String number = ((Button) event.getSource()).getText();
        String text = txt_result.getText();

        if (text.equals("Алдаа")) {
            txt_result.clear();
            text = "";
            isStartNumber = true;
        }

        if (isStartNumber) {
            if (number.equals(".")) {
                txt_result.setText("0.");
            } else {
                txt_result.setText(number);
            }

            isStartNumber = false;
            return;
        }

        if (number.equals(".")) {
            if (lastNumberHasDot(text)) {
                return;
            }

            if (text.isEmpty()) {
                txt_result.setText("0.");
            } else {
                txt_result.appendText(".");
            }

            return;
        }

        if (text.equals("0")) {
            txt_result.setText(number);
        } else {
            txt_result.appendText(number);
        }
    }

    @FXML
    void onOperatorClick(ActionEvent event) {
        String text = txt_result.getText();
        String op = ((Button) event.getSource()).getText();

        if (text.isEmpty() || text.equals("Алдаа")) {
            return;
        }

        if (op.equals("x")) {
            op = "*";
        }

        if (op.equals("×")) {
            op = "*";
        }

        if (op.equals("÷")) {
            op = "/";
        }

        txt_result.appendText(op);
        operator = op;
        isStartNumber = false;
    }

    @FXML
    void onPlusMinusClick(ActionEvent event) {
        String text = txt_result.getText();

        if (!text.isEmpty() && !text.equals("Алдаа")) {
            try {
                double number = calculate(text);
                number = -number;
                txt_result.setText(String.valueOf(number));
                isStartNumber = true;
            } catch (Exception e) {
                txt_result.setText("Алдаа");
                isStartNumber = true;
            }
        }
    }

    @FXML
    void onRootClick(ActionEvent event) {
        String text = txt_result.getText();

        if (!text.isEmpty() && !text.equals("Алдаа")) {
            try {
                double number = calculate(text);

                if (number < 0) {
                    txt_result.setText("Алдаа");
                    isStartNumber = true;
                    return;
                }

                number = Math.sqrt(number);
                txt_result.setText(String.valueOf(number));
                isStartNumber = true;
            } catch (Exception e) {
                txt_result.setText("Алдаа");
                isStartNumber = true;
            }
        }
    }

    private boolean lastNumberHasDot(String text) {
        for (int i = text.length() - 1; i >= 0; i--) {
            char c = text.charAt(i);

            if (c == '.') {
                return true;
            }

            if (c == '+' || c == '-' || c == '*' || c == '/' || c == '(' || c == ')') {
                return false;
            }
        }

        return false;
    }

    private double calculate(String input) {
        final String text = input
                .replace("×", "*")
                .replace("÷", "/")
                .replace("x", "*");

        return new Object() {
            int pos = -1;
            int ch;

            void nextChar() {
                pos++;
                ch = pos < text.length() ? text.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') {
                    nextChar();
                }

                if (ch == charToEat) {
                    nextChar();
                    return true;
                }

                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();

                if (pos < text.length()) {
                    throw new RuntimeException();
                }

                return x;
            }

            double parseExpression() {
                double x = parseTerm();

                while (true) {
                    if (eat('+')) {
                        x += parseTerm();
                    } else if (eat('-')) {
                        x -= parseTerm();
                    } else {
                        return x;
                    }
                }
            }

            double parseTerm() {
                double x = parseFactor();

                while (true) {
                    if (eat('*')) {
                        x *= parseFactor();
                    } else if (eat('/')) {
                        x /= parseFactor();
                    } else {
                        return x;
                    }
                }
            }

            double parseFactor() {
                if (eat('+')) {
                    return parseFactor();
                }

                if (eat('-')) {
                    return -parseFactor();
                }

                double x;
                int startPos = pos;

                if (eat('(')) {
                    x = parseExpression();

                    if (!eat(')')) {
                        throw new RuntimeException();
                    }

                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') {
                        nextChar();
                    }

                    x = Double.parseDouble(text.substring(startPos, pos));

                } else {
                    throw new RuntimeException();
                }

                return x;
            }
        }.parse();
    }
}