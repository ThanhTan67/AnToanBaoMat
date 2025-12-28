package view;

import controller.ChuKyDienTuControll;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.*;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class ChuKyDienTuPanel extends JPanel {
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private JTextArea inputTextArea;
    private JTextArea signatureTextArea;
    private JTextField publicKeyTextField;
    private JTextField privateKeyTextField;

    public ChuKyDienTuPanel(int width, int height) {
        setBackground(Color.WHITE);
        setLayout(null);
        setPreferredSize(new Dimension(width, height));

        addTitleLabel(width);
        addKeyDisplay();
        addInputTextArea();
        addOutputTextArea();
        addActionButtons();
        addCopyrightLabel(width);
    }

    private void addTitleLabel(int width) {
        JLabel title = new JLabel("Chữ Ký Điện Tử");
        title.setFont(TITLE_FONT);
        title.setBounds(0, 20, width, 30);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);
    }

    private void addInputTextArea() {
        JLabel labelInput = createLabel("Nhập văn bản hoặc chọn file:", 40, 160, 250, 25);
        inputTextArea = createTextArea();
        JScrollPane inputScrollPane = new JScrollPane(inputTextArea);
        inputScrollPane.setBounds(40, 190, 500, 100);

        add(labelInput);
        add(inputScrollPane);

        JButton importButton = createButton("Import File", 560, 200, 100, 25);
        JButton signButton = createButton("Sign", 575, 240, 60, 25);

        add(importButton);
        add(signButton);

        importButton.addActionListener(e -> importFileContent());
        signButton.addActionListener(e -> {
            try {
                signInputText();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi ký văn bản: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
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
                inputTextArea.setEditable(false); // Không cho phép chỉnh sửa khi đã chọn file
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi chọn tệp: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void signInputText() throws NoSuchAlgorithmException, NoSuchProviderException, SignatureException, IOException, InvalidKeyException {
        String textToSign = inputTextArea.getText();
        if (textToSign.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản cần ký.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String signature;
//        ChuKyDienTuControll controller = new ChuKyDienTuControll("DSA", "SHA1PRNG", "SUN");
        if (isFilePath(textToSign)) {
            File file = new File(textToSign);
            if (file.exists()) {
                signature = ChuKyDienTuControll.signFile(textToSign);
                signatureTextArea.setText(signature);
            } else {
                JOptionPane.showMessageDialog(this, "Tệp không tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            try {
                signature = ChuKyDienTuControll.sign(textToSign);
                signatureTextArea.setText(signature);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi ký văn bản: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }

    }

    private void verifySignature() throws Exception {
        String inputText = inputTextArea.getText().trim();
        String signatureText = signatureTextArea.getText();

        if (inputText.isEmpty() || signatureText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản và chữ ký cần xác thực.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean result = false;
//        ChuKyDienTuControll chuKyDienTuControll = new ChuKyDienTuControll("DSA", "SHA1PRNG", "SUN");
        System.out.println(publicKeyTextField.getText());
        System.out.println(privateKeyTextField.getText());
        ChuKyDienTuControll.getPublicKeyFromString(publicKeyTextField.getText());

        if (isFilePath(inputText)) {
            File file = new File(inputText);
            if (file.exists()) {
                result = ChuKyDienTuControll.verifyFile(inputText, signatureText);
                if (result) {
                    JOptionPane.showMessageDialog(this, "Chữ ký hợp lệ.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Chữ ký không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "File không tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            result = ChuKyDienTuControll.verify(inputText, signatureText);
            if (result) {
                JOptionPane.showMessageDialog(this, "Chữ ký hợp lệ.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Chữ ký không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }

    }

    // Hàm kiểm tra nếu input là một đường dẫn tệp
    private boolean isFilePath(String input) {
        File file = new File(input);
        return file.exists() && file.isFile();  // Kiểm tra nếu là một tệp hợp lệ
    }


    private void addOutputTextArea() {
        JLabel labelOutput = createLabel("Chữ ký:", 40, 310, 250, 25);
        signatureTextArea = createTextArea();
        JScrollPane outputScrollPane = new JScrollPane(signatureTextArea);
        outputScrollPane.setBounds(40, 340, 500, 140);
        signatureTextArea.setEditable(false);
        signatureTextArea.setBackground(Color.white);
        add(labelOutput);
        add(outputScrollPane);
    }

    private void addKeyDisplay() {
        // Public Key Text Field
        JLabel labelPrivateKey = createLabel("Private Key:", 40, 60, 250, 25);
        privateKeyTextField = createTextField();
        privateKeyTextField.setBounds(140, 60, 250, 25);

        // Khởi tạo publicKeyTextField trước khi sử dụng
        publicKeyTextField = createTextField();  // Sửa lỗi tại đây, thêm dòng khởi tạo publicKeyTextField
        publicKeyTextField.setBounds(140, 100, 250, 25);

        // Private Key Text Field
        JLabel labelPublicKey = createLabel("Public Key:", 40, 100, 250, 25);

        // Buttons for generating, saving, and loading keys
        JButton generateButton = createButton("Generate", 410, 100, 80, 25);
        // Action Listener cho nút Generate
        generateButton.addActionListener(e -> {
            try {
                generateKeys();  // Tạo khóa mới
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi tạo khóa: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        add(labelPublicKey);
        add(publicKeyTextField);
        add(labelPrivateKey);
        add(privateKeyTextField);
        add(generateButton);
    }

    private void generateKeys() throws NoSuchAlgorithmException, NoSuchProviderException {
        ChuKyDienTuControll controller = new ChuKyDienTuControll("DSA", "SHA1PRNG", "SUN");
        controller.genKey();  // Tạo cặp khóa mới

        // Hiển thị khóa public và private trong các JTextField dưới dạng Base64
        publicKeyTextField.setText(controller.getPublicKeyString());  // Lấy khóa công khai dưới dạng Base64
        privateKeyTextField.setText(controller.getPrivateKeyString());  // Lấy khóa riêng tư dưới dạng Base64
    }


    private void addActionButtons() {
        JButton verifyButton = createButton("Verify", 140, 500, 80, 25);  // Di chuyển verifyButton sang bên phải phần JTextArea
        JButton copySignatureButton = createButton("Copy", 40, 500, 80, 25);  // Nút Copy Signature

        JButton resetButton = createButton("Reset", 240, 500, 80, 25);

        add(verifyButton);
        add(copySignatureButton);
        add(resetButton);

        verifyButton.addActionListener(e -> {
            try {
                verifySignature();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xác thực chữ ký: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        copySignatureButton.addActionListener(e -> copySignatureToClipboard());  // Thêm hành động cho nút Copy Signature
        resetButton.addActionListener(e -> resetFields());
    }


    private void copySignatureToClipboard() {
        String signature = signatureTextArea.getText();
        if (signature == null || signature.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có chữ ký để sao chép!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StringSelection stringSelection = new StringSelection(signature);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
        JOptionPane.showMessageDialog(this, "Chữ ký đã được sao chép vào clipboard!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void resetFields() {
        inputTextArea.setText("");
        signatureTextArea.setText("");
        publicKeyTextField.setText("");
        privateKeyTextField.setText("");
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

    private JTextField createTextField() {
        JTextField textField = new JTextField();
        textField.setFont(LABEL_FONT);
        return textField;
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
        copyrightLabel.setBounds(0, 535, width, 20); // Chính giữa phía dưới
        copyrightLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(copyrightLabel);
    }
}
