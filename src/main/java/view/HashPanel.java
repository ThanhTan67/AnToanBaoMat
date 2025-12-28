package view;

import controller.HashControll;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.*;

public class HashPanel extends JPanel {

    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private JComboBox<String> comboAlgorithm;
    private JTextArea inputTextArea;
    private JTextArea outputTextArea;

    private String inputText = "";
    private String outputText = "";
    private String selectedAlgorithm = "MD5";  // Mặc định là MD5

    public HashPanel(int width, int height) {
        setBackground(Color.WHITE);
        setLayout(null);
        setPreferredSize(new Dimension(width, height));

        addTitleLabel(width);
        addAlgorithmComboBox();
        addInputTextArea();
        addOutputTextArea();
        addActionButtons();
//        addFooterLabel(width);
        addCopyrightLabel(width);
    }

    private void addTitleLabel(int width) {
        JLabel title = new JLabel("Giải Thuật Hash và Mã Hóa");
        title.setFont(TITLE_FONT);
        title.setBounds(0, 20, width, 30);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);
    }

    private void addAlgorithmComboBox() {
        JLabel labelAlgorithm = createLabel("Chọn giải thuật:", 40, 80, 120, 25);
        String[] algorithms = {"MD5", "SHA-1", "SHA-224", "SHA-256", "SHA-384", "SHA-512"};
        comboAlgorithm = new JComboBox<>(algorithms);
        comboAlgorithm.setFont(LABEL_FONT);
        comboAlgorithm.setBounds(160, 80, 200, 25);

        comboAlgorithm.addActionListener(e -> selectedAlgorithm = (String) comboAlgorithm.getSelectedItem());

        add(labelAlgorithm);
        add(comboAlgorithm);
    }

    private void addInputTextArea() {
        JLabel labelInput = createLabel("Nhập văn bản/file:", 40, 130, 250, 25);
        inputTextArea = createTextArea();
        JScrollPane inputScrollPane = new JScrollPane(inputTextArea);
        inputScrollPane.setBounds(40, 160, 500, 100);

        add(labelInput);
        add(inputScrollPane);

        // Add "Import File" and "Hash" buttons next to the input textarea
        JButton importButton = createButton("Import File", 560, 180, 90, 25);
        JButton hashButton = createButton("Hash", 570, 220, 70, 25);

        add(importButton);
        add(hashButton);

        // Action listeners
        importButton.addActionListener(e -> importFileContent());
        hashButton.addActionListener(e -> hashInputText());
    }

    private void addOutputTextArea() {
        JLabel labelOutput = createLabel("Kết quả:", 40, 270, 250, 25);
        outputTextArea = createTextArea();
        outputTextArea.setBackground(Color.white);
        outputTextArea.setEditable(false);
        JScrollPane outputScrollPane = new JScrollPane(outputTextArea);
        outputScrollPane.setBounds(40, 300, 500, 140);

        add(labelOutput);
        add(outputScrollPane);
    }

    private void addActionButtons() {
        JButton copyButton = createButton("Copy", 40, 460, 60, 25);
        JButton resetButton = createButton("Reset", 120, 460, 70, 25);

        add(copyButton);
        add(resetButton);

        // Copy action
        copyButton.addActionListener(e -> copyHashToClipboard());

        // Reset action
        resetButton.addActionListener(e -> resetFields());
    }

    private void importFileContent() {
        JFileChooser fileChooser = new JFileChooser();
        int returnValue = fileChooser.showOpenDialog(this);

        if (returnValue == JFileChooser.APPROVE_OPTION) {
            try {
                // Lấy tệp đã chọn
                File file = fileChooser.getSelectedFile();

                // Lấy đường dẫn của tệp và gán vào ô nhập liệu
                String filePath = file.getAbsolutePath();
                inputTextArea.setText(filePath);
                inputTextArea.setEditable(false);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi chọn tệp: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void hashInputText() {
        inputText = inputTextArea.getText();  // Lấy văn bản từ TextArea
        if (inputText.isEmpty()) {  // Kiểm tra nếu không có văn bản
            JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản hoặc đường dẫn tệp cần băm.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Mã hóa nội dung trước khi băm (nếu nhập là một tệp)
        String hashedText;
        if (isFilePath(inputText)) {  // Kiểm tra nếu inputText là một đường dẫn tệp
            // Đọc nội dung tệp
            File file = new File(inputText);
            if (file.exists()) {
                hashedText = HashControll.hashFile(selectedAlgorithm, inputText);  // Băm nội dung tệp
            } else {
                JOptionPane.showMessageDialog(this, "Tệp không tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

        } else {
            // Băm văn bản bình thường
            hashedText = HashControll.hashText(selectedAlgorithm, inputText);
        }

        if (hashedText == null || hashedText.isEmpty()) {  // Kiểm tra kết quả băm
            JOptionPane.showMessageDialog(this, "Không thể băm văn bản. Vui lòng kiểm tra lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } else {
            outputTextArea.setText(hashedText);  // Hiển thị kết quả vào TextArea
        }
    }

    // Hàm kiểm tra nếu input là một đường dẫn tệp
    private boolean isFilePath(String input) {
        File file = new File(input);
        return file.exists() && file.isFile();  // Kiểm tra nếu là một tệp hợp lệ
    }


    private String hashText(String algorithm, String text) {
        // Hàm băm văn bản sử dụng thuật toán được chọn (ví dụ MD5, SHA-256...)
        // Code băm ở đây (bạn có thể tái sử dụng MaHoaHashControll)
        return HashControll.hashText(algorithm, text);
    }

    private void copyHashToClipboard() {
        String hashText = outputTextArea.getText();
        if (hashText == null || hashText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có kết quả để sao chép!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StringSelection stringSelection = new StringSelection(hashText);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
        JOptionPane.showMessageDialog(this, "Kết quả đã được sao chép vào clipboard!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void resetFields() {
        inputTextArea.setText("");
        outputTextArea.setText("");
        comboAlgorithm.setSelectedIndex(0);  // Reset lại ComboBox
        inputTextArea.setEditable(true);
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
