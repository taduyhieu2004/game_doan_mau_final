package client.view.util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Helper class cho các hiệu ứng UI đẹp
 */
public class UIHelper {
    
    /**
     * Vẽ gradient background
     */
    public static void paintGradientBackground(Graphics2D g2d, Component component, 
                                                Color color1, Color color2) {
        int width = component.getWidth();
        int height = component.getHeight();
        GradientPaint gradient = new GradientPaint(
            0, 0, color1,
            width, height, color2
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);
    }
    
    /**
     * Vẽ gradient background với góc bo tròn
     */
    public static void paintRoundedGradient(Graphics2D g2d, int x, int y, 
                                           int width, int height, int arc,
                                           Color color1, Color color2) {
        RoundRectangle2D roundedRect = new RoundRectangle2D.Float(x, y, width, height, arc, arc);
        GradientPaint gradient = new GradientPaint(
            x, y, color1,
            x + width, y + height, color2
        );
        g2d.setPaint(gradient);
        g2d.fill(roundedRect);
    }
    
    /**
     * Tạo button với style đẹp
     */
    public static JButton createStyledButton(String text, Color bgColor, Color hoverColor, 
                                            Color textColor, int width, int height) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color color = getModel().isPressed() ? hoverColor.darker() : 
                             (getModel().isRollover() ? hoverColor : bgColor);
                
                // Vẽ nền với bo tròn
                int arc = 15;
                RoundRectangle2D roundedRect = new RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), arc, arc
                );
                
                // Gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, color,
                    getWidth(), getHeight(), color.darker()
                );
                g2d.setPaint(gradient);
                g2d.fill(roundedRect);
                
                // Border
                g2d.setColor(color.brighter());
                g2d.setStroke(new BasicStroke(2));
                g2d.draw(roundedRect);
                
                g2d.dispose();
                
                super.paintComponent(g);
            }
        };
        
        button.setPreferredSize(new Dimension(width, height));
        button.setForeground(textColor);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    /**
     * Tạo text field với style đẹp
     */
    public static JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Vẽ nền trắng với bo tròn
                int arc = 10;
                RoundRectangle2D roundedRect = new RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), arc, arc
                );
                
                g2d.setColor(Color.WHITE);
                g2d.fill(roundedRect);
                
                // Border với hiệu ứng focus
                if (isFocusOwner()) {
                    g2d.setColor(new Color(70, 130, 180));
                    g2d.setStroke(new BasicStroke(2.5f));
                } else {
                    g2d.setColor(new Color(200, 200, 200));
                    g2d.setStroke(new BasicStroke(1.5f));
                }
                g2d.draw(roundedRect);
                
                g2d.dispose();
                
                super.paintComponent(g);
            }
        };
        
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        field.setOpaque(false);
        
        return field;
    }
    
    /**
     * Tạo password field với style đẹp
     */
    public static JPasswordField createStyledPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Vẽ nền trắng với bo tròn
                int arc = 10;
                RoundRectangle2D roundedRect = new RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), arc, arc
                );
                
                g2d.setColor(Color.WHITE);
                g2d.fill(roundedRect);
                
                // Border với hiệu ứng focus
                if (isFocusOwner()) {
                    g2d.setColor(new Color(70, 130, 180));
                    g2d.setStroke(new BasicStroke(2.5f));
                } else {
                    g2d.setColor(new Color(200, 200, 200));
                    g2d.setStroke(new BasicStroke(1.5f));
                }
                g2d.draw(roundedRect);
                
                g2d.dispose();
                
                super.paintComponent(g);
            }
        };
        
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        field.setOpaque(false);
        
        return field;
    }
    
    /**
     * Tạo text field với style đẹp và kích thước lớn hơn (dùng cho form đăng ký)
     */
    public static JTextField createLargeStyledTextField(int columns, int width, int height) {
        JTextField field = createStyledTextField(columns);
        field.setPreferredSize(new Dimension(width, height));
        field.setMinimumSize(new Dimension(width, height));
        return field;
    }
    
    /**
     * Tạo password field với style đẹp và kích thước lớn hơn (dùng cho form đăng ký)
     */
    public static JPasswordField createLargeStyledPasswordField(int columns, int width, int height) {
        JPasswordField field = createStyledPasswordField(columns);
        field.setPreferredSize(new Dimension(width, height));
        field.setMinimumSize(new Dimension(width, height));
        return field;
    }
    
    /**
     * Tạo label với shadow effect
     */
    public static JLabel createStyledLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                // Vẽ shadow
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x + 2, y + 2);
                
                // Vẽ text chính
                g2d.setColor(getForeground());
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        
        label.setFont(font);
        label.setForeground(color);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        
        return label;
    }
    
    /**
     * Tạo panel với glassmorphism effect
     */
    public static JPanel createGlassPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass effect
                int arc = 20;
                RoundRectangle2D roundedRect = new RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), arc, arc
                );
                
                // Semi-transparent white background
                g2d.setColor(new Color(255, 255, 255, 200));
                g2d.fill(roundedRect);
                
                // Border
                g2d.setColor(new Color(255, 255, 255, 100));
                g2d.setStroke(new BasicStroke(2));
                g2d.draw(roundedRect);
                
                g2d.dispose();
            }
        };
    }
}


