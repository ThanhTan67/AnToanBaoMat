package view;

import javax.swing.*;
import java.awt.*;

public class IntroPanel extends JPanel {
    public IntroPanel(int width, int height) {
        // Set layout and background
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Title label
        JLabel titleLabel = new JLabel("An Toàn Và Bảo Mật Hệ Thống Thông Tin");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Footer label
        JLabel footerLabel = new JLabel(
                "<html><div style='text-align: center;'><b>Giảng Viên:</b> ThS. Phan Đình Long<br>"
                        + "<b>Sinh Viên Thực Hiện:</b> Cao Thành Tân<br>"
                        + "<b>Mã Số Sinh Viên:</b> 21130528</div></html>"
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

        // Add components to the panel
        add(titleLabel, BorderLayout.NORTH);
        add(footerLabel, BorderLayout.CENTER);
        add(facultyLabel, BorderLayout.SOUTH);
    }
}
