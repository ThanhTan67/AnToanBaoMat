package view;

import controller.VigenereControll;

import javax.swing.*;
import java.awt.*;

public class VigenerePanel extends JPanel {

    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private JTextArea inputTextArea;
    private JTextField keyField;
    private JTextArea outputTextArea;

    public VigenerePanel(int width, int height) {
        setBackground(Color.WHITE);
        setLayout(null);
        setPreferredSize(new Dimension(width, height));

        addTitleLabel(width);
        addInputTextArea();
        addKeyField();
        addOutputTextArea();
        addActionButtons();
        addCopyrightLabel(width);
    }

    private void addTitleLabel(int width) {
        JLabel title = new JLabel("Mã Hóa Vigenere Cipher");
        title.setFont(TITLE_FONT);
        title.setBounds(0, 20, width, 30);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);
    }

    private void addInputTextArea() {
        JLabel labelInput = createLabel("Nhập văn bản:", 40, 80, 250, 25);
        inputTextArea = createTextArea();
        JScrollPane inputScrollPane = new JScrollPane(inputTextArea);
        inputScrollPane.setBounds(40, 110, 540, 140);

        add(labelInput);
        add(inputScrollPane);
    }

    private void addKeyField() {
        JLabel labelKey = createLabel("Khóa:", 40, 270, 80, 25);
        keyField = new JTextField();
        keyField.setFont(LABEL_FONT);
        keyField.setBounds(100, 270, 200, 25);

        add(labelKey);
        add(keyField);
    }

    private void addOutputTextArea() {
        JLabel labelOutput = createLabel("Kết quả mã hóa:", 40, 310, 250, 25);
        outputTextArea = createTextArea();
        outputTextArea.setEditable(false);
        outputTextArea.setBackground(Color.white);
        JScrollPane outputScrollPane = new JScrollPane(outputTextArea);
        outputScrollPane.setBounds(40, 340, 540, 140);

        add(labelOutput);
        add(outputScrollPane);
    }

    private void addActionButtons() {
        JButton encryptButton = createButton("Encrypt", 40, 500, 80, 25);
        JButton decryptButton = createButton("Decrypt", 140, 500, 80, 25);
        JButton resetButton = createButton("Reset", 240, 500, 80, 25);

        add(encryptButton);
        add(decryptButton);
        add(resetButton);

        // Thực hiện mã hóa
        encryptButton.addActionListener(e -> performEncryption());
        // Thực hiện giải mã
        decryptButton.addActionListener(e -> performDecryption());
        // Reset các trường
        resetButton.addActionListener(e -> resetFields());
    }

    private void performEncryption() {
        String inputText = inputTextArea.getText();
        String key = keyField.getText();

        if (inputText.isEmpty() || key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản và khóa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String encryptedText = VigenereControll.encrypt(inputText, key);
            outputTextArea.setText(encryptedText);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Đã xảy ra lỗi khi mã hóa.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performDecryption() {
        String inputText = inputTextArea.getText();
        String key = keyField.getText();

        if (inputText.isEmpty() || key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản và khóa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String decryptedText = VigenereControll.decrypt(inputText, key);
            outputTextArea.setText(decryptedText);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Đã xảy ra lỗi khi giải mã.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetFields() {
        inputTextArea.setText("");
        keyField.setText("");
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
