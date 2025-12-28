package view;

import controller.DichChuyenControll;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

public class DichChuyenPanel extends JPanel {
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private JButton copyButton, encryptButton, decryptButton, resetButton;
    private JTextField keyField;
    private JTextArea inputTextArea;
    private JTextArea outputTextArea;
    private final DichChuyenControll maHoaController;

    public DichChuyenPanel(int width, int height) {
        setBackground(Color.WHITE);
        setLayout(null);
        setPreferredSize(new Dimension(width, height));
        maHoaController = new DichChuyenControll(); // Khởi tạo controller

        addTitleLabel(width);
        addInputTextArea();
        addKeyInputField();
        addOutputTextArea();
        addActionButtons();
//        addFooterLabel(width);
        addCopyrightLabel(width);
    }

    private void addTitleLabel(int width) {
        JLabel title = new JLabel("Mã Hóa Dịch Chuyển");
        title.setFont(TITLE_FONT);
        title.setBounds(0, 20, width, 30);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);
    }

    private void addInputTextArea() {
        JLabel labelInput = createLabel("Nhập văn bản:", 40, 70, 250, 25);
        inputTextArea = createTextArea();
        JScrollPane inputScrollPane = new JScrollPane(inputTextArea);
        inputScrollPane.setBounds(40, 100, 580, 100);

        add(labelInput);
        add(inputScrollPane);
    }

    private void addKeyInputField() {
        JLabel labelKey = createLabel("Nhập khóa:", 40, 220, 150, 25);
        keyField = new JTextField();
        keyField.setBounds(140, 220, 210, 25);

        JButton encryptButton = createButton("Encrypt", 360, 220, 80, 25);
        encryptButton.addActionListener(e -> encryptText());

        add(labelKey);
        add(keyField);
        add(encryptButton);
    }

    private void addOutputTextArea() {
        JLabel labelOutput = createLabel("Kết quả:", 40, 260, 250, 25);
        outputTextArea = createTextArea();
        outputTextArea.setEditable(false);
        JScrollPane outputScrollPane = new JScrollPane(outputTextArea);
        outputScrollPane.setBounds(40, 290, 580, 140);
        outputTextArea.setBackground(Color.white);

        add(labelOutput);
        add(outputScrollPane);
    }

    private void addActionButtons() {
        copyButton = createButton("Copy", 40, 450, 60, 25);
//        copyButton.setEnabled(false);
        decryptButton = createButton("Decrypt", 120, 450, 80, 25);
//        decryptButton.setEnabled(false);
        resetButton = createButton("Reset", 220, 450, 70, 25);
//        resetButton.setEnabled(false);
        copyButton.addActionListener(e -> copyToClipboard());
        decryptButton.addActionListener(e -> decryptText());
        resetButton.addActionListener(e -> resetFields());

        add(copyButton);
        add(decryptButton);
        add(resetButton);
    }

    // Phương thức mã hóa
    private void encryptText() {
        try {
            String text = inputTextArea.getText();
            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản cần mã hóa.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Lấy giá trị khóa dịch chuyển từ ô nhập liệu
            int shift = Integer.parseInt(keyField.getText());

            // Gọi phương thức encrypt với tham số shift
            String encryptedText = maHoaController.encrypt(text, shift);

            // Hiển thị kết quả mã hóa
            outputTextArea.setText(encryptedText);  // Hiển thị văn bản mã hóa trong ô output
//            copyButton.setEnabled(true);
//            decryptButton.setEnabled(true);
//            resetButton.setEnabled(true);
//            JOptionPane.showMessageDialog(this, "Văn bản đã được mã hóa thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Khóa phải là số nguyên hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Phương thức giải mã
    private void decryptText() {
        try {
            String text = outputTextArea.getText();
            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản cần giải mã.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Lấy giá trị khóa dịch chuyển từ ô nhập liệu
            int shift = Integer.parseInt(keyField.getText());

            // Gọi phương thức decrypt với tham số shift
            String decryptedText = maHoaController.decrypt(text, shift);

            // Hiển thị kết quả giải mã trong ô output
            outputTextArea.setText(decryptedText);  // Hiển thị văn bản giải mã trong ô output
//            decryptButton.setEnabled(false);
//            copyButton.setEnabled(true);
            JOptionPane.showMessageDialog(this, "Văn bản đã được giải mã thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Khóa phải là số nguyên hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void copyToClipboard() {
        String text = outputTextArea.getText();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có kết quả để sao chép!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringSelection selection = new StringSelection(text);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
        copyButton.setEnabled(false);
        JOptionPane.showMessageDialog(this, "Kết quả đã được sao chép vào clipboard!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void resetFields() {
        inputTextArea.setText("");
        outputTextArea.setText("");
        keyField.setText("");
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
