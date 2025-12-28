package view;

import controller.BatDoiXungControll;
import helper.Algorithm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.Random;

public class BatDoiXungPanel extends JPanel {
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private JComboBox<String> cipherTypeComboBox;

    private JTextArea inputTextArea;
    private JTextArea outputTextArea;
    private JTextField publicKeyField;
    private JTextField privateKeyField;
    private String public_key, private_key;
    private KeyPair keyPair; // Lưu trữ cặp khóa RSA

    public BatDoiXungPanel(int width, int height) {
        setLayout(null);
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(width, height));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        addTitleLabel(width);
        addCipherOptions();
        addKeyFields();
        addInputOutputFields();
        addUtilityButtons();
//        addFooterLabel(width);
        addCopyrightLabel(width);
    }

    private void addTitleLabel(int width) {
        JLabel titleLabel = new JLabel("Mã Hóa Bất Đối Xứng (RSA)");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBounds(0, 20, width, 30);
        add(titleLabel);
    }

    private void addCipherOptions() {
        // Label cho Cipher type
        JLabel cipherTypeLabel = createLabel("Cipher type:", 40, 80, 100, 25);
        cipherTypeComboBox = createComboBox(
                new String[]{"RSA", "RSA/ECB/PKCS1Padding"},
                130, 80, 160, 25
        );

        // Label và JComboBox cho KeySize
        JLabel keySizeLabel = createLabel("Key size:", 310, 80, 80, 25);
        JComboBox<String> keySizeComboBox = createComboBox(
                new String[]{"512 bit", "1024 bit", "2048 bit", "4096 bit"},
                390, 80, 100, 25
        );

        // Nút Generate
        JButton generateButton = createButton("Generate", 510, 80, 90, 25);
        generateButton.addActionListener(e -> generateKeys(keySizeComboBox, cipherTypeComboBox));

        add(cipherTypeLabel);
        add(cipherTypeComboBox);
        add(keySizeLabel);
        add(keySizeComboBox);
        add(generateButton);
    }


    private void addKeyFields() {
        // Public key
        JLabel publicKeyLabel = createLabel("Public key:", 40, 120, 100, 25);
        publicKeyField = new JTextField();
        publicKeyField.setBounds(140, 120, 320, 25);
//        publicKeyField.setEditable(false);
        publicKeyField.setBackground(Color.white);

        // Tạo số ngẫu nhiên từ 100 đến 999
        Random random = new Random();
        int randomNumber = 100 + random.nextInt(900);  // Tạo số ngẫu nhiên từ 100 đến 999


        JButton copyPublicKeyButton = createButton("Copy", 470, 120, 60, 25);
        copyPublicKeyButton.addActionListener(e -> copyToClipboard(publicKeyField.getText()));

        JButton savePublicKeyButton = createButton("Save", 540, 120, 60, 25);
        savePublicKeyButton.addActionListener(e -> saveToFile(publicKeyField.getText(), "Public_Key_BDX_" + randomNumber + ".txt"));

        // Private key
        JLabel privateKeyLabel = createLabel("Private key:", 40, 160, 100, 25);
        privateKeyField = new JTextField();
        privateKeyField.setBounds(140, 160, 320, 25);
//        privateKeyField.setEditable(false);
        privateKeyField.setBackground(Color.white);

        JButton copyPrivateKeyButton = createButton("Copy", 470, 160, 60, 25);
        copyPrivateKeyButton.addActionListener(e -> copyToClipboard(privateKeyField.getText()));

        JButton savePrivateKeyButton = createButton("Save", 540, 160, 60, 25);
        savePrivateKeyButton.addActionListener(e -> saveToFile(privateKeyField.getText(), "Private_Key_BDX_" + randomNumber + ".txt"));

        add(publicKeyLabel);
        add(publicKeyField);
        add(copyPublicKeyButton);
        add(savePublicKeyButton);
        add(privateKeyLabel);
        add(privateKeyField);
        add(copyPrivateKeyButton);
        add(savePrivateKeyButton);
    }

    private void addInputOutputFields() {
        JLabel inputLabel = createLabel("Input text:", 40, 200, 150, 25);
        inputTextArea = createTextArea();
        JScrollPane inputScrollPane = createScrollPane(inputTextArea, 40, 230, 500, 100);

        JButton encryptButton = createButton("Encrypt", 560, 250, 80, 25);
        encryptButton.addActionListener(e -> encryptText(cipherTypeComboBox));
        JLabel outputLabel = createLabel("Output:", 40, 340, 150, 25);
        outputTextArea = createTextArea();
        JScrollPane outputScrollPane = createScrollPane(outputTextArea, 40, 370, 500, 100);
        outputTextArea.setEditable(false);
        outputTextArea.setBackground(Color.white);


        add(inputLabel);
        add(inputScrollPane);
        add(encryptButton);
        add(outputLabel);
        add(outputScrollPane);
    }


    private void addUtilityButtons() {
        JButton copyOutputButton = createButton("Copy", 40, 490, 60, 25);
        copyOutputButton.addActionListener(e -> copyToClipboard(outputTextArea.getText()));

        JButton swapButton = createButton("Swap", 120, 490, 80, 25);
        swapButton.addActionListener(e -> swapInputOutput());

        // Nút Decrypt được di chuyển xuống dưới cùng
        JButton decryptButton = createButton("Decrypt", 220, 490, 80, 25);
        decryptButton.addActionListener(e -> decryptText(cipherTypeComboBox));

        JButton resetButton = createButton("Reset", 320, 490, 80, 25);
        resetButton.addActionListener(e -> resetFields());

        add(decryptButton);
        add(copyOutputButton);
        add(swapButton);
        add(resetButton);
        add(decryptButton);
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
        copyrightLabel.setBounds(0, 535, width, 20);
        copyrightLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(copyrightLabel);
    }

    private JLabel createLabel(String text, int x, int y, int width, int height) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setBounds(x, y, width, height);
        return label;
    }

    private JComboBox<String> createComboBox(String[] items, int x, int y, int width, int height) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setFont(LABEL_FONT);
        comboBox.setBounds(x, y, width, height);
        return comboBox;
    }

    private JButton createButton(String text, int x, int y, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBounds(x, y, width, height);
        return button;
    }

    private JTextArea createTextArea() {
        JTextArea textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        return textArea;
    }

    private JScrollPane createScrollPane(JTextArea textArea, int x, int y, int width, int height) {
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBounds(x, y, width, height);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        return scrollPane;
    }

    private void generateKeys(JComboBox<String> keySizeComboBox, JComboBox<String> cipherTypeComboBox) {
        try {
            // Lấy giá trị từ ComboBox "Key size"
            String keySizeText = (String) keySizeComboBox.getSelectedItem();
            int keySize = Integer.parseInt(keySizeText.replace(" bit", ""));

            // Tạo cặp khóa RSA
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(keySize);
            keyPair = keyPairGenerator.generateKeyPair();

            public_key = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
            private_key = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());

            // Hiển thị khóa lên giao diện
            publicKeyField.setText(public_key);
            privateKeyField.setText(private_key);

            // Thông báo thành công
            JOptionPane.showMessageDialog(this,
                    "Cặp khóa đã được tạo thành công với Key Size: " + keySize + " bits",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi tạo cặp khóa: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }



    private void encryptText(JComboBox<String> cipherTypeComboBox) {
        try {
            // Kiểm tra văn bản đầu vào và cặp khóa
            String inputText = inputTextArea.getText();
            if (inputText.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập văn bản để mã hóa.",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (keyPair == null) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng tạo cặp khóa trước khi mã hóa.",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Lấy Cipher type từ ComboBox
            String cipherType = (String) cipherTypeComboBox.getSelectedItem();

            // Tạo Cipher và mã hóa dữ liệu
//            Cipher cipher = Cipher.getInstance(cipherType);
//            cipher.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());
//            byte[] encryptedData = cipher.doFinal(inputText.getBytes());
            String encryptedData = BatDoiXungControll.encryptText(Algorithm.RSA, inputText, public_key, cipherType);
            // Hiển thị kết quả mã hóa
            outputTextArea.setText(encryptedData);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi mã hóa văn bản: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void swapInputOutput() {
        String temp = inputTextArea.getText();
        inputTextArea.setText(outputTextArea.getText());
        outputTextArea.setText(""); // Clear the output area after swap
    }

    private void decryptText(JComboBox<String> cipherTypeComboBox) {
        try {
            // Kiểm tra văn bản đầu vào và private key
            String inputText = inputTextArea.getText();
            if (inputText.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập văn bản để giải mã.",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String privateKeyText = privateKeyField.getText();
            if (privateKeyText.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập private key để giải mã.",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Lấy Cipher type từ ComboBox
            String cipherType = (String) cipherTypeComboBox.getSelectedItem();

            String encryptedData = BatDoiXungControll.decryptText(Algorithm.RSA, inputText, private_key, cipherType);
            // Hiển thị kết quả mã hóa
            outputTextArea.setText(encryptedData);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi giải mã văn bản: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void resetFields() {
        inputTextArea.setText("");
        outputTextArea.setText("");
        publicKeyField.setText("");
        privateKeyField.setText("");
        keyPair = null;
    }

    private void copyToClipboard(String text) {
        if (!text.isEmpty()) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
            JOptionPane.showMessageDialog(this, "Copied to clipboard!", "Info", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Nothing to copy!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }


    private void saveToFile(String content, String keyType) {
        if (content.isEmpty()) {
            showError("Không có gì để lưu!");
            return;
        }

        try {
            // Lấy thư mục Documents của người dùng (thư mục mặc định trên Windows hoặc macOS)
            String userHome = System.getProperty("user.home");
            String documentsPath = userHome + File.separator + "Documents";

            // Kiểm tra nếu thư mục Documents không tồn tại, thông báo lỗi
            Path documentsDir = Paths.get(documentsPath);
            if (!Files.exists(documentsDir)) {
                showError("Không tìm thấy thư mục Documents.");
                return;
            }

            // Tạo đường dẫn đầy đủ cho tệp tin trong thư mục Documents
            Path filePath = Paths.get(documentsPath, keyType);

            // Viết nội dung vào tệp tin
            Files.write(filePath, content.getBytes());

            // Hiển thị đường dẫn tuyệt đối của tệp tin
            JOptionPane.showMessageDialog(this, "Đã lưu tại: " + filePath.toAbsolutePath(), "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            showError("Lỗi khi lưu file: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
