package view;

import controller.AffineControll;

import javax.swing.*;
import java.awt.*;

public class AffinePanel extends JPanel {
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private JTextField aField, bField; // Nhập a và b
    private JTextArea inputTextArea, outputTextArea; // TextArea cho văn bản đầu vào và kết quả

    public AffinePanel(int width, int height) {
        setBackground(Color.WHITE);
        setLayout(null);
        setPreferredSize(new Dimension(width, height));

        addTitleLabel(width);
        addKeyFields();
        addInputTextArea();
        addOutputTextArea();
        addActionButtons();
        addCopyrightLabel(width);
    }

    private void addTitleLabel(int width) {
        JLabel title = new JLabel("Affine Cipher");
        title.setFont(TITLE_FONT);
        title.setBounds(0, 20, width, 30);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);
    }

    private void addKeyFields() {
        JLabel aLabel = createLabel("Hệ số a:", 40, 80, 60, 25);
        aField = new JTextField();
        aField.setFont(LABEL_FONT);
        aField.setBounds(100, 80, 80, 25);

        JLabel bLabel = createLabel("Hệ số b:", 200, 80, 60, 25);
        bField = new JTextField();
        bField.setFont(LABEL_FONT);
        bField.setBounds(260, 80, 80, 25);

        add(aLabel);
        add(aField);
        add(bLabel);
        add(bField);
    }

    private void addInputTextArea() {
        JLabel labelInput = createLabel("Nhập văn bản:", 40, 130, 250, 25);
        inputTextArea = createTextArea();
        JScrollPane inputScrollPane = new JScrollPane(inputTextArea);
        inputScrollPane.setBounds(40, 160, 540, 140);

        add(labelInput);
        add(inputScrollPane);
    }

    private void addOutputTextArea() {
        JLabel labelOutput = createLabel("Kết quả:", 40, 310, 250, 25);
        outputTextArea = createTextArea();
        outputTextArea.setBackground(Color.white);
        outputTextArea.setEditable(false);
        JScrollPane outputScrollPane = new JScrollPane(outputTextArea);
        outputScrollPane.setBounds(40, 340, 540, 140);

        add(labelOutput);
        add(outputScrollPane);
    }

    private void addActionButtons() {
        JButton encryptButton = createButton("Encrypt", 40, 500, 100, 25);
        JButton decryptButton = createButton("Decrypt", 160, 500, 100, 25);
        JButton resetButton = createButton("Reset", 280, 500, 70, 25);

        add(encryptButton);
        add(decryptButton);
        add(resetButton);

        encryptButton.addActionListener(e -> executeAffineCipher(true));  // Mã hóa
        decryptButton.addActionListener(e -> executeAffineCipher(false)); // Giải mã
        resetButton.addActionListener(e -> resetFields());
    }

    private void executeAffineCipher(boolean isEncrypt) {
        try {
            int a = Integer.parseInt(aField.getText().trim());
            int b = Integer.parseInt(bField.getText().trim());
            String inputText = inputTextArea.getText().trim();

            if (inputText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (AffineControll.modInverse(a, 26) == -1) {
                JOptionPane.showMessageDialog(this, "Hệ số a không có nghịch đảo trong mod 26!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = isEncrypt
                    ? AffineControll.encrypt(inputText, a, b)
                    : AffineControll.decrypt(inputText, a, b);
            outputTextArea.setText(result);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Hệ số a và b phải là số nguyên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetFields() {
        aField.setText("");
        bField.setText("");
        inputTextArea.setText("");
        outputTextArea.setText("");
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
