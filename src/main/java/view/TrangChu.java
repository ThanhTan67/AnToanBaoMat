package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.Border;

//import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

public class TrangChu extends JFrame {
    private int WIDTH = 900;
    private int HEIGHT = 600;

    private JPanel contentPanel; // Khai báo biến toàn cục cho contentPanel
    private String currentActiveTab = "Giới thiệu"; // Track the current active tab
    private JToggleButton modeToggleButton; // For toggling between Light and Dark mode
    private static int WIDTH_PANEL_CONTENT_MAIN = 1100 - (1100 / 3 + 80);
    private static int HEIGHT_PANEL_CONTENT_MAIN = 650 - (650 / 6 + 60);
    private JPanel sidebarPanel;

    public TrangChu() {
        // Set up the frame
        setTitle("An Toàn Và Bảo Mật Hệ Thống Thông Tin");
        setBackground(Color.lightGray);
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        // Ngăn không cho người dùng thay đổi kích thước cửa sổ
        setResizable(false);

        // Apply FlatLaf macOS style
        UIManager.put("Button.arc", 999);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("TextComponent.arc", 999);
        FlatLightLaf.setup();

        // Main panel layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);

        sidebarPanel = new JPanel(new BorderLayout());
        sidebarPanel.setBackground(new Color(241, 241, 241)); // macOS-like light grey sidebar
        sidebarPanel.setPreferredSize(new Dimension(200, getHeight()));

        // Sidebar list
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> itemList = new JList<>(listModel);
        itemList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        itemList.setBackground(new Color(241, 241, 241));
        itemList.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Apply custom renderer for list
        itemList.setCellRenderer(new CustomListCellRenderer(new Color(241, 241, 241)));
        sidebarPanel.add(itemList, BorderLayout.CENTER);

        // Content Panel
        contentPanel = new IntroPanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN); // Mặc định là panel "Giới thiệu"

        // Add panels to main frame
        mainPanel.add(sidebarPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Default tab (Giới thiệu)
        updateSidebar(listModel, "Home");
        itemList.setSelectedIndex(1); // Set "Giới thiệu" as active (index 1)

        // Add toggle button for Light/Dark mode
        modeToggleButton = new JToggleButton("Night");
//        modeToggleButton.addActionListener(e -> toggleMode());
        modeToggleButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        modeToggleButton.setBounds(10, 450, 60, 30);
//        sidebarPanel.add(modeToggleButton);

        // Handle mouse clicks on sidebar
        itemList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int index = itemList.locationToIndex(evt.getPoint());
                String item = itemList.getModel().getElementAt(index);

                // Skip disabled items
                if (item.startsWith("DISABLED:") || item.trim().equals(currentActiveTab)) {
                    return; // Do nothing
                }

                // Handle "Thoát"
                if (item.trim().equals("Thoát")) {
                    int confirm = JOptionPane.showConfirmDialog(
                            TrangChu.this, // Parent component
                            "Bạn có chắc muốn thoát chương trình không?",
                            "Xác nhận thoát",
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                    );

                    if (confirm == JOptionPane.OK_OPTION) {
                        System.exit(0); // Thoát chương trình
                    } else {
                        // Nếu chọn "Hủy", không làm gì và giữ nguyên trạng thái hiện tại
                        itemList.setSelectedValue(currentActiveTab, true); // Đặt lại tab đang active
                    }
                    return; // Không xử lý tiếp
                }
                // Change content based on selected item
                contentPanel.removeAll(); // Clear existing content

                if (item.trim().equals("Giới thiệu")) {
                    contentPanel.add(new IntroPanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN)); // Load "Giới thiệu" panel
                } else if (item.trim().equals("Dịch chuyển")) {
                    contentPanel.add(new DichChuyenPanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN));
                } else if (item.trim().equals("Thay thế")) {
                    contentPanel.add(new ThayThePanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN));
                } else if (item.trim().equals("Hill")) {
                    contentPanel.add(new HillPanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN));
                } else if (item.trim().equals("Affine")) {
                    contentPanel.add(new AffinePanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN));
                } else if (item.trim().equals("Vigenere")) {
                    contentPanel.add(new VigenerePanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN));
                } else if (item.trim().equals("Đối xứng")) {
                    contentPanel.add(new DoiXungPanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN));
                } else if (item.trim().equals("Bất đối xứng")) {
                    contentPanel.add(new BatDoiXungPanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN));
                } else if (item.trim().equals("Hash")) {
                    contentPanel.add(new HashPanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN));
                } else if (item.trim().equals("Chữ ký điện tử")) {
                    contentPanel.add(new ChuKyDienTuPanel(WIDTH_PANEL_CONTENT_MAIN, HEIGHT_PANEL_CONTENT_MAIN));
                } else {
                    JLabel placeholder = new JLabel("Chức năng đang phát triển: " + item.trim());
                    placeholder.setHorizontalAlignment(SwingConstants.CENTER);
                    contentPanel.add(placeholder);
                }

                contentPanel.revalidate();
                contentPanel.repaint();

                // Update current active tab
                currentActiveTab = item.trim();
                System.out.println("Item clicked: " + currentActiveTab);
            }
        });
    }

    private void updateSidebar(DefaultListModel<String> listModel, String tabName) {
        // Clear previous elements
        listModel.clear();

        // Add menu items, marking "Trang chủ" and "Giải Thuật" as disabled
        listModel.addElement("DISABLED:Trang chủ");
        listModel.addElement("      Giới thiệu");
        listModel.addElement("      Thoát");
        listModel.addElement("DISABLED:Giải Thuật");
        listModel.addElement("      Dịch chuyển");
        listModel.addElement("      Thay thế");
        listModel.addElement("      Hill");
        listModel.addElement("      Affine");
        listModel.addElement("      Vigenere");
        listModel.addElement("      Đối xứng");
        listModel.addElement("      Bất đối xứng");
        listModel.addElement("      Hash");
        listModel.addElement("      Chữ ký điện tử");
    }

//    private void changePanelColors(Color contentBackground, Color sidebarBackground) {
//        // Change content panel color
//        contentPanel.setBackground(contentBackground);
//
//        // Change sidebar panel color
//        sidebarPanel.setBackground(sidebarBackground);
//
//        // Change the background of the sidebar menu items
//        updateMenuItemsBackground(sidebarBackground);
//    }
//
//    private void updateMenuItemsBackground(Color sidebarBackground) {
//        // Loop through all components in the sidebar and update their background color
//        for (Component component : sidebarPanel.getComponents()) {
//            if (component instanceof JList) {
//                JList<String> itemList = (JList<String>) component;
//
//                // Change background of the JList itself
//                itemList.setBackground(sidebarBackground);
//
//                // Update the list cell renderer to adjust the text and item colors
//                itemList.setCellRenderer(new CustomListCellRenderer(sidebarBackground));
//            }
//        }
//    }

    // Method to toggle between Light and Dark mode
//    private void toggleMode() {
//        try {
//            if (modeToggleButton.isSelected()) {
//                UIManager.setLookAndFeel(new FlatDarkLaf());
//                modeToggleButton.setText("Light Mode");
//                changePanelColors(Color.DARK_GRAY, new Color(37, 37, 37)); // Dark mode colors
//            } else {
//                UIManager.setLookAndFeel(new FlatLightLaf());
//                modeToggleButton.setText("Dark Mode");
//                changePanelColors(Color.WHITE, new Color(241, 241, 241)); // Light mode colors
//            }
//            // Revalidate and repaint after changing the look and feel
//            SwingUtilities.updateComponentTreeUI(this);
//        } catch (UnsupportedLookAndFeelException e) {
//            e.printStackTrace();
//        }
//    }

    // Custom renderer to disable items
    static class CustomListCellRenderer extends DefaultListCellRenderer {
        private Color sidebarBackground;

        // Constructor to receive sidebar background color
        public CustomListCellRenderer(Color sidebarBackground) {
            this.sidebarBackground = sidebarBackground;
        }

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            String item = value.toString();
            boolean isDisabled = item.startsWith("DISABLED:");

            // Create a label for rendering
            JLabel label = (JLabel) super.getListCellRendererComponent(list, item.replace("DISABLED:", ""), index, isSelected, cellHasFocus);

            // Add border and background color logic
            if (isDisabled) {
                label.setForeground(Color.black);
                label.setEnabled(false); // Disable the item by making it unselectable
                label.setBackground(sidebarBackground); // Set the disabled background color
                label.setBorder(BorderFactory.createEmptyBorder()); // No border when disabled
            } else if (isSelected) {
                label.setBackground(new Color(102, 152, 201)); // Background color when item is selected
                label.setForeground(Color.WHITE); // White text when selected

                // Set rounded corners for the selected item
                Border roundedBorder = BorderFactory.createLineBorder(new Color(102, 152, 201), 1); // Set the border color and thickness
                label.setBorder(BorderFactory.createCompoundBorder(roundedBorder, BorderFactory.createEmptyBorder(5, 10, 5, 10))); // Round the corners
            } else {
                label.setBackground(sidebarBackground); // Default background color from sidebar
                label.setForeground(Color.BLACK); // Default text color
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); // Default border
            }

            // Make sure the background is rendered
            label.setOpaque(true);
            return label;
        }
    }

}
