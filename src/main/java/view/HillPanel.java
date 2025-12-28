package view;

import controller.HillControll;

import javax.swing.*;
import java.awt.*;

public class HillPanel extends JPanel {

    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private JTextArea inputTextArea;
    private JTextArea outputTextArea;
    private JTextField rowsField;
    private JTextField colsField;
    private JPanel matrixPanel;

    public HillPanel(int width, int height) {
        setBackground(Color.WHITE);
        setLayout(null);
        setPreferredSize(new Dimension(width, height));

        addTitleLabel(width);
        addInputTextArea();
        addMatrixInputFields();
        addOutputTextArea();
        addActionButtons();
        addCopyrightLabel(width);
    }

    private void addTitleLabel(int width) {
        JLabel title = new JLabel("Mã Hóa Hill Cipher");
        title.setFont(TITLE_FONT);
        title.setBounds(0, 20, width, 30);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);
    }

    private void addInputTextArea() {
        JLabel labelInput = createLabel("Nhập văn bản:", 40, 80, 250, 25);
        inputTextArea = createTextArea();
        JScrollPane inputScrollPane = new JScrollPane(inputTextArea);
        inputScrollPane.setBounds(40, 110, 540, 110);

        add(labelInput);
        add(inputScrollPane);
    }

    private void addMatrixInputFields() {
        JLabel labelMatrix = createLabel("Kích cỡ ma trận:", 40, 230, 250, 25);
        JLabel labelRows = createLabel("Số dòng:", 40, 250, 100, 25);
        JLabel labelCols = createLabel("Số cột:", 40, 280, 100, 25);

        rowsField = new JTextField("2");
        rowsField.setBounds(150, 250, 50, 25);
        colsField = new JTextField("2");
        colsField.setBounds(150, 280, 50, 25);

        JButton generateMatrixButton = createButton("Tạo ma trận", 220, 270, 100, 30);
        generateMatrixButton.addActionListener(e -> generateMatrix());

        matrixPanel = new JPanel();
        matrixPanel.setLayout(new GridLayout(2, 2, 5, 5));
        matrixPanel.setBounds(350, 230, 300, 100);
        matrixPanel.setBackground(Color.WHITE);

        add(labelMatrix);
        add(labelRows);
        add(rowsField);
        add(labelCols);
        add(colsField);
        add(generateMatrixButton);
        add(matrixPanel);
    }

    private void generateMatrix() {
        try {
            int rows = Integer.parseInt(rowsField.getText());
            int cols = Integer.parseInt(colsField.getText());

            // Kiểm tra ma trận có phải là ma trận vuông không
            if (rows != cols) {
                JOptionPane.showMessageDialog(this, "Ma trận phải là ma trận vuông (số dòng = số cột).", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (rows > 5 || cols > 5) {
                JOptionPane.showMessageDialog(this, "Kích thước ma trận không thể lớn hơn 5x5.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Xóa các thành phần cũ trong matrixPanel và thiết lập lưới mới
            matrixPanel.removeAll();
            matrixPanel.setLayout(new GridLayout(rows, cols, 5, 5));

            // Thêm các ô nhập liệu mới cho ma trận
            for (int i = 0; i < rows * cols; i++) {
                JTextField cellField = new JTextField();
                cellField.setHorizontalAlignment(JTextField.CENTER);
                matrixPanel.add(cellField);
            }

            // Cập nhật giao diện
            matrixPanel.revalidate();
            matrixPanel.repaint();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên hợp lệ cho kích thước ma trận.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void addOutputTextArea() {
        JLabel labelOutput = createLabel("Kết quả mã hóa:", 40, 310, 250, 30);
        outputTextArea = createTextArea();
        outputTextArea.setEditable(false);
        outputTextArea.setBackground(Color.white);
        JScrollPane outputScrollPane = new JScrollPane(outputTextArea);
        outputScrollPane.setBounds(40, 340, 540, 120);

        add(labelOutput);
        add(outputScrollPane);
    }

    private void addActionButtons() {
        JButton encryptButton = createButton("Encrypt", 40, 480, 80, 25);
        JButton decryptButton = createButton("Decrypt", 140, 480, 80, 25);
        JButton resetButton = createButton("Reset", 240, 480, 80, 25);

        add(encryptButton);
        add(decryptButton);
        add(resetButton);

        encryptButton.addActionListener(e -> performEncryption());
        decryptButton.addActionListener(e -> performDecryption());
        resetButton.addActionListener(e -> resetFields());
    }

    private void performEncryption() {
        String inputText = inputTextArea.getText();
        if (inputText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int rows = Integer.parseInt(rowsField.getText());
            int cols = Integer.parseInt(colsField.getText());

            if (rows > 5 || cols > 5) {
                JOptionPane.showMessageDialog(this, "Kích thước ma trận không thể lớn hơn 5x5.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Lấy ma trận khóa từ người dùng
            int[][] key = new int[rows][cols];
            int index = 0;
            for (Component component : matrixPanel.getComponents()) {
                if (component instanceof JTextField) {
                    JTextField textField = (JTextField) component;
                    String value = textField.getText();
                    key[index / cols][index % cols] = Integer.parseInt(value);
                    index++;
                }
            }

            // Kiểm tra tính hợp lệ của ma trận khóa
            if (!isKeyMatrixValid(key)) {
                return;
            }

            // Thực hiện mã hóa
            String encryptedText = HillControll.encrypt(inputText, key);
            outputTextArea.setText(encryptedText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập giá trị hợp lệ cho ma trận.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Có lỗi trong quá trình mã hóa: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performDecryption() {
        String inputText = inputTextArea.getText();
        if (inputText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int rows = Integer.parseInt(rowsField.getText());
            int cols = Integer.parseInt(colsField.getText());

            // Kiểm tra kích thước ma trận hợp lệ
            if (rows > 5 || cols > 5) {
                JOptionPane.showMessageDialog(this, "Kích thước ma trận không thể lớn hơn 5x5.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Khởi tạo ma trận khóa
            int[][] key = new int[rows][cols];
            int index = 0;
            boolean isMatrixEmpty = true;

            // Lấy ma trận từ các ô nhập liệu trong matrixPanel
            for (Component component : matrixPanel.getComponents()) {
                if (component instanceof JTextField) {
                    JTextField textField = (JTextField) component;
                    String value = textField.getText();

                    if (!value.isEmpty()) {
                        isMatrixEmpty = false;  // Nếu có giá trị trong ô, ma trận không rỗng
                        try {
                            key[index / cols][index % cols] = Integer.parseInt(value);
                        } catch (NumberFormatException e) {
                            // Nếu giá trị không phải số nguyên, báo lỗi
                            JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên cho ma trận.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }
                    index++;
                }
            }

            // Nếu ma trận chưa có giá trị nào, thông báo lỗi
            if (isMatrixEmpty) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập ma trận khóa.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Thực hiện giải mã với ma trận khóa
            String decryptedText = HillControll.decrypt(inputText, key);
            if (decryptedText == null) {
                JOptionPane.showMessageDialog(this, "Không thể giải mã văn bản.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            } else {
                outputTextArea.setText(decryptedText);
            }

        } catch (Exception e) {
            // In ra lỗi chi tiết trong console để dễ dàng kiểm tra
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Có lỗi trong quá trình giải mã: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


    private boolean isKeyMatrixValid(int[][] key) {
        int n = key.length;
        if (key.length != key[0].length) {
            JOptionPane.showMessageDialog(this, "Ma trận khóa phải là ma trận vuông.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Tính định thức của ma trận
        int determinant = calculateDeterminant(key, n);
        int determinantMod26 = (determinant % 26 + 26) % 26; // Đảm bảo kết quả không âm

        // Kiểm tra điều kiện định thức
        if (determinantMod26 == 0 || gcd(determinantMod26, 26) != 1) {
            JOptionPane.showMessageDialog(this, "Ma trận không khả nghịch. Vui lòng nhập lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    // Hàm tính định thức của ma trận (đệ quy)
    private int calculateDeterminant(int[][] matrix, int n) {
        if (n == 1) {
            return matrix[0][0];
        }
        if (n == 2) {
            return matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0];
        }

        int determinant = 0;
        for (int k = 0; k < n; k++) {
            int[][] subMatrix = new int[n - 1][n - 1];
            for (int i = 1; i < n; i++) {
                for (int j = 0, col = 0; j < n; j++) {
                    if (j == k) continue;
                    subMatrix[i - 1][col++] = matrix[i][j];
                }
            }
            determinant += matrix[0][k] * calculateDeterminant(subMatrix, n - 1) * (k % 2 == 0 ? 1 : -1);
        }
        return determinant;
    }

    // Hàm tìm GCD (ước số chung lớn nhất)
    private int gcd(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    private void resetFields() {
        inputTextArea.setText("");
        outputTextArea.setText("");
        rowsField.setText("2");
        colsField.setText("2");
        matrixPanel.removeAll();
        matrixPanel.revalidate();
        matrixPanel.repaint();
    }

    private JLabel createLabel(String text, int x, int y, int width, int height) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setBounds(x, y, width, height);
        return label;
    }

    private JTextArea createTextArea() {
        JTextArea textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        return textArea;
    }

    private JButton createButton(String text, int x, int y, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBounds(x, y, width, height);
        return button;
    }

    private void addCopyrightLabel(int width) {
        JLabel copyrightLabel = new JLabel("Copyright © 2024 Cao Thành Tân");
        copyrightLabel.setFont(BUTTON_FONT);
        copyrightLabel.setForeground(Color.GRAY);
        copyrightLabel.setBounds(0, 535, width, 20);
        copyrightLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(copyrightLabel);
    }
}
