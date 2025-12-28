package view;

import controller.DoiXungControll;
import helper.Algorithm;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DoiXungPanel extends JPanel {

	// Constants for common properties
	private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
	private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
	private static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 12);

	private static final String[] ALGORITHMS = { "AES", "DES", "Blowfish", "Serpent", "TwoFish" };
	private static final String[] MODES = { "ECB/PKCS5", "CBC/PKCS5", "CFB/PKCS5", "OFB/PKCS5", "ECB/ISO10126",
			"CBC/ISO10126", "CFB/ISO10126", "OFB/ISO10126" };
	private static final String[] KEY_SIZES = { "128 bit", "192 bit", "256 bit" };

	private JComboBox<String> comboAlgorithm;
	private JComboBox<String> comboMode;
	private JComboBox<String> comboKeySize;
	private JTextField keyField;
	private String selectedAlgorithm = null;
	private String selectedMode = null;
	private int keySize = 0;
	private JTextArea inputTextArea;
	private JTextArea encryptedTextArea;
	private JTextArea decryptedTextArea;

	private JScrollPane encryptedScrollPane;
	private JScrollPane decryptedScrollPane;
	private JScrollPane inputScrollPane;
	private String textKeySize;

	public DoiXungPanel(int width, int height) {
		setBackground(Color.WHITE);
		setLayout(null);
		setPreferredSize(new Dimension(width, height));

		addTitleLabel(width);
		addAlgorithmComboBox();
		addModeComboBox();
		addKeySizeComboBox();
		addKeyInputField();
		addEncryptComponents();
		addEncryptedTextArea();
		addDecryptedTextArea();
//        addFooterLabel(width);
		addCopyrightLabel(width);
	}

	private void addTitleLabel(int width) {
		JLabel title = new JLabel("Mã Hóa Đối Xứng");
		title.setFont(TITLE_FONT);
		title.setBounds(0, 20, width, 30);
		title.setHorizontalAlignment(SwingConstants.CENTER);
		add(title);
	}

	private void addAlgorithmComboBox() {
		JLabel labelAlgorithm = createLabel("Chọn giải thuật:", 40, 80, 120, 25);
		comboAlgorithm = createComboBox(ALGORITHMS, 160, 80, 200, 25);
		add(labelAlgorithm);
		add(comboAlgorithm);

		comboAlgorithm.addActionListener(e -> {
			selectedAlgorithm = (String) comboAlgorithm.getSelectedItem();

			// Đảm bảo rằng key size được cập nhật ngay lập tức
			SwingUtilities.invokeLater(() -> {
				updateKeySizeOptions(); // Cập nhật key size ngay lập tức
				comboKeySize.setSelectedIndex(0); // Đảm bảo chọn index 0 mặc định
			});
		});
	}

	private void updateKeySizeOptions() {
		comboKeySize.removeAllItems(); // Xóa tất cả lựa chọn trước đó
		switch (selectedAlgorithm) {
		case "AES":
		case "Serpent":
		case "TwoFish":
			comboKeySize.addItem("128 bit");
			comboKeySize.addItem("192 bit");
			comboKeySize.addItem("256 bit");
			keySize = 128; // Mặc định 128 bit
			break;
		case "DES":
			comboKeySize.addItem("56 bit");
			keySize = 56; // DES chỉ hỗ trợ 56 bit
			break;
		case "Blowfish":
			comboKeySize.addItem("32 bit");
			comboKeySize.addItem("64 bit");
			comboKeySize.addItem("128 bit");
			comboKeySize.addItem("256 bit");
			comboKeySize.addItem("448 bit");
			keySize = 32; // Mặc định 32 bit
			break;
		case "Vigenere":
			JOptionPane.showMessageDialog(this, "Thuật toán Vigenere không hỗ trợ độ dài key cố định.", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			keySize = 0; // Đặt 0 cho các thuật toán không hỗ trợ key cố định
			break;
		default:
			JOptionPane.showMessageDialog(this, "Thuật toán không hợp lệ hoặc chưa được hỗ trợ.", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			keySize = 0;
			break;
		}

		comboKeySize.setSelectedIndex(0); // Thiết lập lựa chọn mặc định
	}

	private void addModeComboBox() {
		JLabel labelMode = createLabel("Mode/Padding:", 40, 120, 120, 25);
		comboMode = createComboBox(MODES, 160, 120, 200, 25);
		add(labelMode);
		add(comboMode);

		comboMode.addActionListener(e -> selectedMode = (String) comboMode.getSelectedItem());
	}

	private void addKeySizeComboBox() {
		comboKeySize = createComboBox(KEY_SIZES, 380, 120, 100, 25);
		add(comboKeySize);

		comboKeySize.addActionListener(e -> {
			if (comboKeySize.getSelectedItem() != null) {
				try {
					textKeySize = comboKeySize.getSelectedItem().toString();
					System.out.println("Key size:" + textKeySize);
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(this, "Độ dài Key không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
					keySize = 0; // Reset nếu gặp lỗi
				}
			} else {
				keySize = 0; // Reset nếu không có lựa chọn
			}
		});

	}

	private void addKeyInputField() {
		JLabel labelKey = createLabel("Key:", 40, 160, 100, 25);
		keyField = new JTextField();
		keyField.setBounds(90, 160, 200, 25);
		JButton generateKey = createButton("Generate", 310, 160, 80, 25);
		JButton copyKey = createButton("Copy", 400, 160, 60, 25);
		JButton saveKey = createButton("Save", 470, 160, 60, 25); // Thêm nút Save

		add(labelKey);
		add(keyField);
		add(generateKey);
		add(copyKey);
		add(saveKey); // Thêm nút Save vào giao diện

		// Generate Key action
		generateKey.addActionListener(e -> generateKey());

		// Copy Key action
		copyKey.addActionListener(e -> copyKeyToClipboard());

		// Save Key action
		saveKey.addActionListener(e -> saveToFile(keyField.getText(), selectedAlgorithm + "_Key.txt"));
	}

	private void saveToFile(String content, String keyType) {
		System.out.println(content);
		if (content.isEmpty()) {
			showError("Không có gì để lưu!");
			return;
		}

		try {
			// Lấy thư mục Documents của người dùng (thư mục mặc định trên Windows hoặc
			// macOS)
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
			Files.write(filePath, content.getBytes(StandardCharsets.UTF_8));

			// Hiển thị đường dẫn tuyệt đối của tệp tin
			JOptionPane.showMessageDialog(this, "Đã lưu tại: " + filePath.toAbsolutePath(), "Thông báo",
					JOptionPane.INFORMATION_MESSAGE);
		} catch (IOException e) {
			showError("Lỗi khi lưu file: " + e.getMessage());
		}
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
	}

	private void generateKey() {
		// Kiểm tra thuật toán đã chọn, nếu không có thì sử dụng mặc định
		if (selectedAlgorithm == null || selectedAlgorithm.isEmpty()) {
			selectedAlgorithm = "AES"; // Giá trị mặc định cho thuật toán
			comboAlgorithm.setSelectedItem("AES"); // Đồng bộ giao diện
		}

		// Kiểm tra mode đã chọn, nếu không có thì sử dụng mặc định
		if (selectedMode == null || selectedMode.isEmpty()) {
			selectedMode = "ECB/PKCS5"; // Giá trị mặc định cho mode
			comboMode.setSelectedItem("ECB/PKCS5"); // Đồng bộ giao diện
		}

		// Kiểm tra kích thước key đã chọn, nếu không có thì sử dụng mặc định
		if (keySize == 0) {
			switch (selectedAlgorithm.toUpperCase()) {
			case Algorithm.AES:
			case Algorithm.TWO_FISH:
			case Algorithm.BLOW_FISH:
			case Algorithm.SERPENT:
				keySize = 128; // Mặc định cho AES, Serpent, Twofish
				comboKeySize.setSelectedItem("128 bit"); // Đồng bộ giao diện
				break;
			case "DES":
				keySize = 56; // Mặc định cho DES
				comboKeySize.setSelectedItem("56 bit");
				break;
			case "Blowfish":
				keySize = 32; // Mặc định cho Blowfish
				comboKeySize.setSelectedItem("32 bit");
				break;
			default:
				keySize = 128; // Giá trị mặc định chung
				comboKeySize.setSelectedItem("128 bit");
				break;
			}
		}
		keySize = Integer.parseInt(textKeySize.replaceAll("[^0-9]", ""));
		System.out.println(keySize);
		// Tạo key dựa trên giá trị đã xác định
		String key = DoiXungControll.createKeyRandom(selectedAlgorithm, keySize);

		// Hiển thị kết quả
		if (key == null || key.isEmpty() || key.equalsIgnoreCase("NOT_FOUND_ALGORITHM")) {
			JOptionPane.showMessageDialog(this, "Không thể tạo Key với thuật toán và kích thước đã chọn.", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		} else {
			keyField.setText(key);
//            JOptionPane.showMessageDialog(this, "Key đã được tạo thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
		}
	}

	private void copyKeyToClipboard() {
		String key = keyField.getText();

		if (key == null || key.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Không có Key để sao chép!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
			return;
		}

		StringSelection stringSelection = new StringSelection(key);
		Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
		JOptionPane.showMessageDialog(this, "Key đã được sao chép vào clipboard!", "Thông báo",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private void addEncryptComponents() {
		JLabel labelInput = createLabel("Nhập văn bản/file cần mã hóa:", 40, 200, 250, 25);
		inputTextArea = createTextArea();
		inputScrollPane = new JScrollPane(inputTextArea);
		inputScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
		inputScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		inputScrollPane.setBounds(40, 230, 450, 80);

		JButton encryptButton = createButton("Encrypt", 515, 230, 80, 25);
		JButton importFile = createButton("Import File", 510, 270, 90, 25);

		add(labelInput);
		add(inputScrollPane);
		add(encryptButton);
		add(importFile);

		// Encrypt action
		encryptButton.addActionListener(e -> encryptText(inputTextArea));

		// Import File action
		importFile.addActionListener(e -> importFileContent());
	}

	private void addEncryptedTextArea() {
		JLabel encryptedLabel = createLabel("Văn bản đã được mã hóa:", 40, 320, 250, 25);
		encryptedTextArea = createTextArea();
		encryptedTextArea.setBackground(Color.white);
		encryptedTextArea.setEditable(false);
		encryptedScrollPane = new JScrollPane(encryptedTextArea);
		encryptedScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
		encryptedScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		encryptedScrollPane.setBounds(40, 350, 300, 120);

		add(encryptedLabel);
		add(encryptedScrollPane);
	}

	private void addDecryptedTextArea() {
		JLabel decryptedLabel = createLabel("Văn bản được giải mã:", 350, 320, 250, 25);
		decryptedTextArea = createTextArea();
		decryptedTextArea.setBackground(Color.white);
		decryptedTextArea.setEditable(false);
		decryptedScrollPane = new JScrollPane(decryptedTextArea);
		decryptedScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
		decryptedScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		decryptedScrollPane.setBounds(350, 350, 300, 120);

		JButton copyEncrypted = createButton("Copy", 40, 490, 60, 25);
		JButton decryptButton = createButton("Decrypt", 120, 490, 80, 25);
		JButton resetButton = createButton("Reset", 220, 490, 70, 25);

		add(decryptedLabel);
		add(decryptedScrollPane);
		add(copyEncrypted);
		add(decryptButton);
		add(resetButton);

		// Copy Encrypted action
		copyEncrypted.addActionListener(e -> copyEncryptedToClipboard());

		// Decrypt action
		decryptButton.addActionListener(e -> decryptText(decryptedTextArea));

		// Reset action
		resetButton.addActionListener(e -> resetFields());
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

	private void encryptText(JTextArea inputTextArea) {
		String textToEncrypt = inputTextArea.getText();

		if (textToEncrypt.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản hoặc đường dẫn tệp cần mã hóa.", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (isFilePath(textToEncrypt)) { // Kiểm tra nếu là một tệp
			File file = new File(textToEncrypt);
			if (!file.exists()) {
				JOptionPane.showMessageDialog(this, "Tệp không tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
				return;
			}

			// Lấy thư mục Documents của người dùng
			String userDocumentsPath = System.getProperty("user.home") + File.separator + "Documents";
			File documentsFolder = new File(userDocumentsPath);
			if (!documentsFolder.exists()) {
				documentsFolder.mkdir(); // Tạo thư mục Documents nếu chưa tồn tại
			}

			// Tạo tên tệp đích với tiền tố là tên thuật toán mã hóa
			String destFileName = selectedAlgorithm + "_Encrypt_" + file.getName();
			File destFile = new File(documentsFolder, destFileName);

			// Mã hóa tệp
			int result = DoiXungControll.encryptFileWithKeyBase64(selectedAlgorithm, "", file.getAbsolutePath(),
					destFile.getAbsolutePath(), keyField.getText(), selectedMode);

			if (result == 1) {
				JOptionPane.showMessageDialog(this, "Tệp đã được mã hóa và lưu tại: " + destFile.getAbsolutePath(),
						"Thông báo", JOptionPane.INFORMATION_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Lỗi khi mã hóa tệp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		} else {
			// Mã hóa văn bản thông thường
			String encryptedText = DoiXungControll.encryptTextWithKeyBase64(selectedAlgorithm, "selectedMode",
					textToEncrypt, keyField.getText(), selectedMode);
			if (encryptedText == null || encryptedText.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Không thể mã hóa. Vui lòng kiểm tra thông tin nhập.", "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			} else {
				JTextArea encryptedTextArea = (JTextArea) encryptedScrollPane.getViewport().getView();
				encryptedTextArea.setText(encryptedText);
			}
		}
	}

	private void decryptText(JTextArea decryptedTextArea) {
		String encryptedText = inputTextArea.getText();

		System.out.println(encryptedTextArea.getText());

		if (encryptedText.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập văn bản hoặc đường dẫn tệp đã mã hóa.", "Thông báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (isFilePath(encryptedText)) { // Kiểm tra nếu là một tệp
			File file = new File(encryptedText);
			if (!file.exists()) {
				JOptionPane.showMessageDialog(this, "Tệp không tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
				return;
			}

			// Lấy thư mục Documents của người dùng
			String userDocumentsPath = System.getProperty("user.home") + File.separator + "Documents";
			File documentsFolder = new File(userDocumentsPath);
			if (!documentsFolder.exists()) {
				documentsFolder.mkdir(); // Tạo thư mục Documents nếu chưa tồn tại
			}

			// Tạo tên tệp đích với tiền tố là tên thuật toán mã hóa
			String destFileName = selectedAlgorithm + "_Decrypt_" + file.getName().split("_")[2];
			File destFile = new File(documentsFolder, destFileName);

			// Giải mã tệp
			int result = DoiXungControll.decryptFileWithKeyBase64(selectedAlgorithm, "", encryptedText,
					destFile.getAbsolutePath(), keyField.getText(), selectedMode);

			if (result == 1) {
				JOptionPane.showMessageDialog(this, "Tệp đã được giải mã và lưu tại: " + destFile.getAbsolutePath(),
						"Thông báo", JOptionPane.INFORMATION_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Lỗi khi giải mã tệp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		} else {
			System.out.println(selectedAlgorithm + " " + keyField.getText() + " " + selectedMode);
			// Giải mã văn bản thông thường
			String decryptedText = DoiXungControll.decryptTextWithKeyBase64(selectedAlgorithm, "",
					encryptedTextArea.getText(), keyField.getText(), selectedMode);
			if (decryptedText == null || decryptedText.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Không thể giải mã. Vui lòng kiểm tra thông tin nhập.", "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			} else {
				decryptedTextArea.setText(decryptedText);
			}
		}
	}

	private boolean isFilePath(String input) {
		File file = new File(input);
		return file.exists() && file.isFile(); // Kiểm tra nếu input là đường dẫn hợp lệ tới tệp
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
				JOptionPane.showMessageDialog(this, "Lỗi khi chọn tệp: " + ex.getMessage(), "Lỗi",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void copyEncryptedToClipboard() {
		JTextArea encryptedTextArea = (JTextArea) ((JScrollPane) getComponent(6)).getViewport().getView();
		String encryptedText = encryptedTextArea.getText();
		if (encryptedText == null || encryptedText.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Không có văn bản để sao chép!", "Cảnh báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		StringSelection stringSelection = new StringSelection(encryptedText);
		Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
		JOptionPane.showMessageDialog(this, "Văn bản đã mã hóa đã được sao chép vào clipboard!", "Thông báo",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private void resetFields() {
		// Xóa nội dung của TextField (Key)
		keyField.setText("");

		// Đảm bảo các tham chiếu đúng tới JTextArea
		JTextArea inputTextArea = (JTextArea) inputScrollPane.getViewport().getView();
		JTextArea encryptedTextArea = (JTextArea) encryptedScrollPane.getViewport().getView();
		JTextArea decryptedTextArea = (JTextArea) decryptedScrollPane.getViewport().getView();

		// Xóa nội dung JTextArea
		inputTextArea.setText("");
		encryptedTextArea.setText("");
		decryptedTextArea.setText("");
		inputTextArea.setEditable(true);

		// Đặt lại các giá trị mặc định cho ComboBox
		comboAlgorithm.setSelectedItem("AES");
		comboMode.setSelectedItem("ECB/PKCS5");
		comboKeySize.setSelectedItem("128 bit");

		// Đặt lại biến nội bộ
		selectedAlgorithm = "AES";
		selectedMode = "ECB/PKCS5";
		keySize = 128;

		// Hiển thị thông báo đã reset
//        JOptionPane.showMessageDialog(this, "Đã đặt lại các trường về giá trị mặc định.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
	}

}