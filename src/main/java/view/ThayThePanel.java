package view;

import controller.ThayTheControll;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.Toolkit;

public class ThayThePanel extends JPanel {
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private JTextField keyFieldBanDau;
    private JTextField keyFieldThayThe;
    private JTextArea inputTextArea;
    private JTextArea outputTextArea;

    // Giá trị mặc định cho bảng chữ cái ban đầu và bảng thay thế
    private static final String DEFAULT_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DEFAULT_SUBSTITUTION = "QAZWSXEDCRFVTGBYHNUJMIKOLP";

    public ThayThePanel(int width, int height) {
        setBackground(Color.WHITE);
        setLayout(null);
        setPreferredSize(new Dimension(width, height));

        addTitleLabel(width);
        addInputTextArea();
        addKeyInputFields();
        addOutputTextArea();
        addActionButtons();
//        addFooterLabel(width);
        addCopyrightLabel(width);
    }

    private void addTitleLabel(int width) {
        JLabel title = new JLabel("Mã Hóa Thay Thế");
        title.setFont(TITLE_FONT);
        title.setBounds(0, 20, width, 30);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);
    }

    private void addInputTextArea() {
        JLabel labelInput = createLabel("Nhập văn bản:", 40, 160, 250, 25);
        inputTextArea = createTextArea();
        JScrollPane inputScrollPane = new JScrollPane(inputTextArea);
        inputScrollPane.setBounds(40, 190, 580, 100);

        add(labelInput);
        add(inputScrollPane);
    }

    private void addKeyInputFields() {
        JLabel labelBanDau = createLabel("Bảng ban đầu:", 40, 70, 100, 25);
        keyFieldBanDau = new JTextField(DEFAULT_ALPHABET);  // Sử dụng giá trị mặc định
        keyFieldBanDau.setBounds(140, 70, 240, 25);

        JLabel labelThayThe = createLabel("Bảng thay thế:", 40, 110, 100, 25);
        keyFieldThayThe = new JTextField(DEFAULT_SUBSTITUTION);  // Sử dụng giá trị mặc định
        keyFieldThayThe.setBounds(140, 110, 240, 25);

        add(labelBanDau);
        add(keyFieldBanDau);
        add(labelThayThe);
        add(keyFieldThayThe);
    }

    private void addOutputTextArea() {
        JLabel labelOutput = createLabel("Kết quả:", 40, 300, 250, 25);
        outputTextArea = createTextArea();
        outputTextArea.setEditable(false);
        JScrollPane outputScrollPane = new JScrollPane(outputTextArea);
        outputScrollPane.setBounds(40, 330, 580, 140);
        outputTextArea.setBackground(Color.white);
        add(labelOutput);
        add(outputScrollPane);
    }

    private void addActionButtons() {
        JButton encryptButton = createButton("Encrypt", 40, 490, 80, 25);
        JButton copyButton = createButton("Copy", 240, 490, 60, 25);
        JButton decryptButton = createButton("Decrypt", 140, 490, 80, 25);
        JButton resetButton = createButton("Reset", 320, 490, 70, 25);

        add(encryptButton);
        add(decryptButton);
        add(copyButton);
        add(resetButton);

        // Action listeners for buttons
        encryptButton.addActionListener(e -> encryptText());
        decryptButton.addActionListener(e -> decryptText());

        // Copy action
        copyButton.addActionListener(e -> copyTextToClipboard());

        resetButton.addActionListener(e -> resetFields());
    }

    private void encryptText() {
        String textToEncrypt = inputTextArea.getText();
        if (textToEncrypt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản cần mã hóa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String originalAlphabet = keyFieldBanDau.getText();
        String substitutionAlphabet = keyFieldThayThe.getText();

        if (originalAlphabet.length() != 26 || substitutionAlphabet.length() != 26) {
            JOptionPane.showMessageDialog(this, "Cả bảng ban đầu và bảng thay thế phải có 26 ký tự.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String encryptedText = ThayTheControll.encrypt(textToEncrypt, originalAlphabet, substitutionAlphabet);
        outputTextArea.setText(encryptedText);
    }

    private void decryptText() {
        String textToDecrypt = outputTextArea.getText();
        if (textToDecrypt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản cần giải mã.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String originalAlphabet = keyFieldBanDau.getText();
        String substitutionAlphabet = keyFieldThayThe.getText();

        if (originalAlphabet.length() != 26 || substitutionAlphabet.length() != 26) {
            JOptionPane.showMessageDialog(this, "Cả bảng ban đầu và bảng thay thế phải có 26 ký tự.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String decryptedText = ThayTheControll.decrypt(textToDecrypt, originalAlphabet, substitutionAlphabet);
        outputTextArea.setText(decryptedText);
    }

    private void copyTextToClipboard() {
        String textToCopy = outputTextArea.getText();
        if (textToCopy.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có kết quả để sao chép!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StringSelection stringSelection = new StringSelection(textToCopy);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
        JOptionPane.showMessageDialog(this, "Kết quả đã được sao chép vào clipboard!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void resetFields() {
        inputTextArea.setText("");
        outputTextArea.setText("");
        keyFieldBanDau.setText(DEFAULT_ALPHABET);  // Đặt lại bảng ban đầu về giá trị mặc định
        keyFieldThayThe.setText(DEFAULT_SUBSTITUTION);  // Đặt lại bảng thay thế về giá trị mặc định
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

//    private void addFooterLabel(int width) {
//        JLabel facultyLabel = new JLabel("Khoa Công Nghệ Thông Tin");
//        facultyLabel.setFont(BUTTON_FONT);
//        facultyLabel.setForeground(Color.GRAY);
//        facultyLabel.setBounds(480, 535, 200, 20);
//        facultyLabel.setHorizontalAlignment(SwingConstants.RIGHT);
//        add(facultyLabel);
//    }

    private void addCopyrightLabel(int width) {
        JLabel copyrightLabel = new JLabel("Copyright © 2024 Cao Thành Tân");
        copyrightLabel.setFont(BUTTON_FONT);
        copyrightLabel.setForeground(Color.GRAY);
        copyrightLabel.setBounds(0, 535, width, 20); // Chính giữa phía dưới
        copyrightLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(copyrightLabel);
    }
}
