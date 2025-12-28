package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import com.formdev.flatlaf.FlatLightLaf;

public class TrangChuUpdated extends JFrame {
    private JPanel panel_menu;

    public TrangChuUpdated() {
        // Set up the frame
        setTitle("An Toàn Và Bảo Mật Hệ Thống Thông Tin");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Apply FlatLaf macOS style
        UIManager.put("Button.arc", 999);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("TextComponent.arc", 999);
        FlatLightLaf.setup();

        // Main panel layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        add(mainPanel);

        // Left Sidebar Panel
        JPanel sidebarPanel = new JPanel(new BorderLayout());
        sidebarPanel.setBackground(new Color(242, 242, 247)); // macOS-like light grey sidebar
        sidebarPanel.setPreferredSize(new Dimension(200, getHeight()));

        // Sidebar list
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> itemList = new JList<>(listModel);
        itemList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        itemList.setBackground(new Color(242, 242, 247));
        itemList.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        sidebarPanel.add(itemList, BorderLayout.CENTER);

        // Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);

        // Title label in main content area
        JLabel titleLabel = new JLabel("An Toàn Và Bảo Mật Hệ Thống Thông Tin");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Footer label
        JLabel footerLabel = new JLabel(
                "<html><div style='text-align: center;'><b>Giảng Viên:</b> ThS. Phan Đình Long<br><b>Sinh Viên Thực Hiện:</b> Cao Thành Tân<br><b>Mã Số Sinh Viên:</b> 21130528</div></html>"
        );
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        footerLabel.setHorizontalAlignment(JLabel.CENTER);
        footerLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Footer right-aligned label
        JLabel facultyLabel = new JLabel("Khoa Công Nghệ Thông Tin");
        facultyLabel.setForeground(Color.gray);
        facultyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        facultyLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        facultyLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 20));

        // Add components to content panel
        contentPanel.add(titleLabel, BorderLayout.NORTH);
        contentPanel.add(footerLabel, BorderLayout.CENTER);
        contentPanel.add(facultyLabel, BorderLayout.SOUTH);

        // Add panels to main frame
        mainPanel.add(sidebarPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Default sidebar content
        updateSidebar(listModel, "Home");
        itemList.setSelectedIndex(0); // Set "Giới thiệu" as active
    }

    private void updateSidebar(DefaultListModel<String> listModel, String tabName) {
        listModel.clear();
        if ("Home".equals(tabName)) {
            listModel.addElement("Giới thiệu");
            listModel.addElement("Thoát");
        } else if ("Algorithm".equals(tabName)) {
            listModel.addElement("Bất Đối Xứng");
            listModel.addElement("Đối xứng");
            listModel.addElement("Hash");
            listModel.addElement("Chữ ký điện tử");
        }
    }

    public static void main(String[] args) {
        try {
            // Use FlatLaf for a macOS-like look
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new TrangChuUpdated().setVisible(true);
        });
    }
}
