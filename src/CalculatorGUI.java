import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;

public class CalculatorGUI extends JFrame {
    private static final String HISTORY_FILE = "calculation_history.txt";

    private final JTextField display;
    private final DefaultListModel<String> historyModel;
    private final DecimalFormat numberFormat;

    private double calculationResult;
    private String operator;
    private String expression;
    private String currentInput;
    private boolean startNewNumber;

    public CalculatorGUI() {
        calculationResult = 0;
        operator = "";
        expression = "";
        currentInput = "0";
        startNewNumber = true;
        numberFormat = new DecimalFormat("0.##########");

        setTitle("Simple Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(620, 470);
        setMinimumSize(new Dimension(520, 390));
        setLocationRelativeTo(null);

        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Segoe UI", Font.BOLD, 32));
        display.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        historyModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JScrollPane historyScroll = new JScrollPane(historyList);
        historyScroll.setBorder(BorderFactory.createTitledBorder("History"));
        historyScroll.setPreferredSize(new Dimension(220, 0));

        JPanel buttonPanel = new JPanel(new GridLayout(5, 4, 8, 8));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] buttons = {
                "C", "Back", "x^2", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "=", ""
        };

        for (String text : buttons) {
            if (text.isEmpty()) {
                buttonPanel.add(new JLabel());
            } else {
                buttonPanel.add(createButton(text));
            }
        }

        JPanel calculatorPanel = new JPanel(new BorderLayout(8, 8));
        calculatorPanel.add(display, BorderLayout.NORTH);
        calculatorPanel.add(buttonPanel, BorderLayout.CENTER);

        add(calculatorPanel, BorderLayout.CENTER);
        add(historyScroll, BorderLayout.EAST);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 20));
        button.setFocusPainted(false);
        button.addActionListener(event -> handleButtonClick(text));
        return button;
    }

    private void handleButtonClick(String value) {
        if (isDigit(value)) {
            enterDigit(value);
            return;
        }

        switch (value) {
            case ".":
                enterDecimal();
                break;
            case "C":
                clear();
                break;
            case "Back":
                backspace();
                break;
            case "x^2":
                square();
                break;
            case "+":
            case "-":
            case "*":
            case "/":
                setOperator(value);
                break;
            case "=":
                calculate();
                break;
            default:
                break;
        }
    }

    private boolean isDigit(String value) {
        return value.length() == 1 && Character.isDigit(value.charAt(0));
    }

    private void enterDigit(String digit) {
        if (startNewNumber || currentInput.equals("0")) {
            currentInput = digit;
            startNewNumber = false;
        } else {
            currentInput += digit;
        }
        updateDisplay();
    }

    private void enterDecimal() {
        if (startNewNumber) {
            currentInput = "0.";
            startNewNumber = false;
        } else if (!currentInput.contains(".")) {
            currentInput += ".";
        }
        updateDisplay();
    }

    private void clear() {
        display.setText("0");
        calculationResult = 0;
        operator = "";
        expression = "";
        currentInput = "0";
        startNewNumber = true;
    }

    private void backspace() {
        if (startNewNumber) {
            return;
        }

        if (currentInput.length() <= 1) {
            currentInput = "0";
            startNewNumber = true;
        } else {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
        }
        updateDisplay();
    }

    private void square() {
        double number = getDisplayNumber();
        double result = number * number;
        String calculation = formatNumber(number) + "^2 = " + formatNumber(result);
        showResult(result);
        saveHistory(calculation);
    }

    private void setOperator(String newOperator) {
        if (operator.isEmpty()) {
            calculationResult = getDisplayNumber();
            expression = formatNumber(calculationResult);
        } else if (!currentInput.isEmpty()) {
            double nextNumber = getDisplayNumber();

            if (operator.equals("/") && nextNumber == 0) {
                JOptionPane.showMessageDialog(this, "Zero se divide nahi kar sakte.", "Error", JOptionPane.ERROR_MESSAGE);
                clear();
                return;
            }

            calculationResult = applyOperation(calculationResult, nextNumber);
            expression += " " + operator + " " + formatNumber(nextNumber);
        }

        operator = newOperator;
        currentInput = "";
        display.setText(expression + " " + operator + " ");
        startNewNumber = true;
    }

    private void calculate() {
        if (operator.isEmpty()) {
            return;
        }

        if (currentInput.isEmpty()) {
            return;
        }

        double nextNumber = getDisplayNumber();

        if (operator.equals("/") && nextNumber == 0) {
            JOptionPane.showMessageDialog(this, "Zero se divide nahi kar sakte.", "Error", JOptionPane.ERROR_MESSAGE);
            clear();
            return;
        }

        double result = applyOperation(calculationResult, nextNumber);

        String calculation = expression + " " + operator + " "
                + formatNumber(nextNumber) + " = " + formatNumber(result);
        showResult(result);
        saveHistory(calculation);
        operator = "";
        expression = "";
    }

    private double applyOperation(double leftNumber, double rightNumber) {
        switch (operator) {
            case "+":
                return leftNumber + rightNumber;
            case "-":
                return leftNumber - rightNumber;
            case "*":
                return leftNumber * rightNumber;
            case "/":
                return leftNumber / rightNumber;
            default:
                return rightNumber;
        }
    }

    private double getDisplayNumber() {
        return Double.parseDouble(currentInput);
    }

    private void showResult(double result) {
        currentInput = formatNumber(result);
        display.setText(currentInput);
        startNewNumber = true;
    }

    private void updateDisplay() {
        if (operator.isEmpty()) {
            display.setText(currentInput);
        } else {
            display.setText(expression + " " + operator + " " + currentInput);
        }
    }

    private String formatNumber(double number) {
        return numberFormat.format(number);
    }

    private void saveHistory(String calculation) {
        historyModel.addElement(calculation);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE, true))) {
            writer.write(calculation);
            writer.newLine();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "History file save nahi ho paayi: " + ex.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CalculatorGUI calculator = new CalculatorGUI();
            calculator.setVisible(true);
        });
    }
}
