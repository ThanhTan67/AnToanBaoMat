package view;

import javax.swing.border.Border;
import java.awt.*;

public class RoundedBorder implements Border {
    private Color color;
    private int cornerRadius;
    private int thickness;

    public RoundedBorder(Color color, int cornerRadius, int thickness) {
        this.color = color;
        this.cornerRadius = cornerRadius;
        this.thickness = thickness;
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(cornerRadius + thickness, cornerRadius + thickness,
                cornerRadius + thickness, cornerRadius + thickness);
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(color);
        g2.setStroke(new BasicStroke(thickness));
        g2.drawRoundRect(x + thickness / 2, y + thickness / 2,
                width - thickness, height - thickness, cornerRadius, cornerRadius);
    }
}
