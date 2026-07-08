import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;

public class CalculatorGUI extends JFrame {
    private JTextField screen;
    private final DefaultListModel<String> history;

    private double answer = 0;
    private String sign = "";
    private String sumText = "";
    private String typed = "0";
    private boolean freshNumber = true;

    private DecimalFormat df = new DecimalFormat("0.##########");

    public CalculatorGUI() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(620, 470);
        setMinimumSize(new Dimension(520, 390));
        setLocationRelativeTo(null);

        screen = new JTextField("0");
        screen.setEditable(false);
        screen.setHorizontalAlignment(JTextField.RIGHT);
        screen.setFont(new Font("Segoe UI", Font.BOLD, 32));
        screen.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        history = new DefaultListModel<>();
        JList<String> historyList = new JList<>(history);
        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setBorder(BorderFactory.createTitledBorder("History"));
        scroll.setPreferredSize(new Dimension(220, 0));

        JPanel buttons = new JPanel(new GridLayout(5, 4, 8, 8));
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] names = {
                "C", "Back", "x^2", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "=", ""
        };

        for (int i = 0; i < names.length; i++) {
            if (names[i].equals("")) {
                buttons.add(new JLabel());
            } else {
                buttons.add(makeButton(names[i]));
            }
        }

        JPanel leftSide = new JPanel(new BorderLayout(8, 8));
        leftSide.add(screen, BorderLayout.NORTH);
        leftSide.add(buttons, BorderLayout.CENTER);

        add(leftSide, BorderLayout.CENTER);
        add(scroll, BorderLayout.EAST);
    }

    private JButton makeButton(String name) {
        JButton b = new JButton(name);
        b.setFont(new Font("Segoe UI", Font.BOLD, 20));
        b.setFocusPainted(false);
        b.addActionListener(e -> buttonPressed(name));
        return b;
    }

    private void buttonPressed(String value) {
        if (value.length() == 1 && Character.isDigit(value.charAt(0))) {
            addDigit(value);
        } else if (value.equals(".")) {
            addPoint();
        } else if (value.equals("C")) {
            clearAll();
        } else if (value.equals("Back")) {
            removeLast();
        } else if (value.equals("x^2")) {
            square();
        } else if (value.equals("=")) {
            equalsPressed();
        } else {
            chooseSign(value);
        }
    }

    private void addDigit(String digit) {
        if (freshNumber || typed.equals("0")) {
            typed = digit;
            freshNumber = false;
        } else {
            typed = typed + digit;
        }
        showTypedValue();
    }

    private void addPoint() {
        if (freshNumber) {
            typed = "0.";
            freshNumber = false;
        } else if (!typed.contains(".")) {
            typed = typed + ".";
        }
        showTypedValue();
    }

    private void clearAll() {
        answer = 0;
        sign = "";
        sumText = "";
        typed = "0";
        freshNumber = true;
        screen.setText("0");
    }

    private void removeLast() {
        if (freshNumber) {
            return;
        }

        if (typed.length() == 1) {
            typed = "0";
            freshNumber = true;
        } else {
            typed = typed.substring(0, typed.length() - 1);
        }
        showTypedValue();
    }

    private void square() {
        double n = getNumber();
        double result = n * n;
        String line = format(n) + "^2 = " + format(result);

        putAnswer(result);
        addHistory(line);
    }

    private void chooseSign(String newSign) {
        if (sign.equals("")) {
            answer = getNumber();
            sumText = format(answer);
        } else if (!typed.equals("")) {
            double n = getNumber();

            if (sign.equals("/") && n == 0) {
                JOptionPane.showMessageDialog(this, "Zero se divide nahi kar sakte.", "Error", JOptionPane.ERROR_MESSAGE);
                clearAll();
                return;
            }

            answer = calculate(answer, n);
            sumText = sumText + " " + sign + " " + format(n);
        }

        sign = newSign;
        typed = "";
        freshNumber = true;
        screen.setText(sumText + " " + sign + " ");
    }

    private void equalsPressed() {
        if (sign.equals("") || typed.equals("")) {
            return;
        }

        double n = getNumber();

        if (sign.equals("/") && n == 0) {
            JOptionPane.showMessageDialog(this, "Zero se divide nahi kar sakte.", "Error", JOptionPane.ERROR_MESSAGE);
            clearAll();
            return;
        }

        double result = calculate(answer, n);
        String line = sumText + " " + sign + " " + format(n) + " = " + format(result);

        putAnswer(result);
        addHistory(line);
        sign = "";
        sumText = "";
    }

    private double calculate(double a, double b) {
        if (sign.equals("+")) {
            return a + b;
        }
        if (sign.equals("-")) {
            return a - b;
        }
        if (sign.equals("*")) {
            return a * b;
        }
        if (sign.equals("/")) {
            return a / b;
        }
        return b;
    }

    private double getNumber() {
        return Double.parseDouble(typed);
    }

    private void putAnswer(double result) {
        typed = format(result);
        screen.setText(typed);
        freshNumber = true;
    }

    private void showTypedValue() {
        if (sign.equals("")) {
            screen.setText(typed);
        } else {
            screen.setText(sumText + " " + sign + " " + typed);
        }
    }

    private String format(double n) {
        return df.format(n);
    }

    private void addHistory(String line) {
        history.addElement(line);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("calculation_history.txt", true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "History file save nahi ho paayi: " + e.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CalculatorGUI c = new CalculatorGUI();
            c.setVisible(true);
        });
    }
}
