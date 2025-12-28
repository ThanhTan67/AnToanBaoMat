package view;

import controller.ChuKyDienTuControll;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

public class KeyDisplayPanel extends JPanel {
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private JTextField publicKeyField;
    private JPasswordField privateKeyField;

    private ChuKyDienTuControll chuKyControll;

    public KeyDisplayPanel() {
        setBackground(Color.WHITE);
        setLayout(null);
        setPreferredSize(new Dimension(600, 200)); // Set a fixed size to ensure it's displayed properly

        addKeyDisplayComponents();
    }

    private void addKeyDisplayComponents() {
        JLabel publicKeyLabel = new JLabel("Public Key:");
        publicKeyLabel.setFont(LABEL_FONT);
        publicKeyLabel.setBounds(40, 30, 100, 25);
        add(publicKeyLabel);

        publicKeyField = new JTextField(chuKyControll.getPublicKeyString());
        publicKeyField.setBounds(140, 30, 400, 25);
        publicKeyField.setEditable(false);
        add(publicKeyField);

        JLabel privateKeyLabel = new JLabel("Private Key:");
        privateKeyLabel.setFont(LABEL_FONT);
        privateKeyLabel.setBounds(40, 80, 100, 25);
        add(privateKeyLabel);

        privateKeyField = new JPasswordField(chuKyControll.getPrivateKeyString());
        privateKeyField.setBounds(140, 80, 400, 25);
        privateKeyField.setEditable(false);
        privateKeyField.setEchoChar('*');
        add(privateKeyField);

        JButton copyButton = new JButton("Copy");
        copyButton.setFont(BUTTON_FONT);
        copyButton.setBounds(250, 120, 100, 25);
        add(copyButton);

        copyButton.addActionListener(e -> {
            StringSelection publicKeySelection = new StringSelection(publicKeyField.getText());
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(publicKeySelection, null);
            JOptionPane.showMessageDialog(KeyDisplayPanel.this, "Public key đã được sao chép vào clipboard!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        });
    }
}
