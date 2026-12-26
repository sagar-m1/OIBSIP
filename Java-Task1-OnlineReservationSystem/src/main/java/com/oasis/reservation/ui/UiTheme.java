
package com.oasis.reservation.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UiTheme {

    // Main colour palette
    public static final Color BACKGROUND = new Color(244, 247, 252);
    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_DARK = new Color(29, 78, 216);
    public static final Color TEXT = new Color(30, 41, 59);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color WHITE = Color.WHITE;
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color LIGHT_BLUE = new Color(239, 246, 255);

    private static final Font NORMAL_FONT =
            new Font("Segoe UI", Font.PLAIN, 14);

    private static final Font BOLD_FONT =
            new Font("Segoe UI", Font.BOLD, 14);

    private UiTheme() {
    }

    public static void configureFrame(JFrame frame) {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(BACKGROUND);
        frame.setBackground(BACKGROUND);
        frame.setLocationRelativeTo(null);
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(NORMAL_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(TEXT);
        return label;
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);

        field.setFont(NORMAL_FONT);
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(PRIMARY);
        field.setOpaque(true);
        field.setPreferredSize(new Dimension(260, 42));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 9),
                new EmptyBorder(7, 12, 7, 12)
        ));

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(PRIMARY, 9),
                        new EmptyBorder(7, 12, 7, 12)
                ));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(BORDER, 9),
                        new EmptyBorder(7, 12, 7, 12)
                ));
            }
        });

        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);

        field.setFont(NORMAL_FONT);
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(PRIMARY);
        field.setOpaque(true);
        field.setPreferredSize(new Dimension(260, 42));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 9),
                new EmptyBorder(7, 12, 7, 12)
        ));

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(PRIMARY, 9),
                        new EmptyBorder(7, 12, 7, 12)
                ));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(BORDER, 9),
                        new EmptyBorder(7, 12, 7, 12)
                ));
            }
        });

        return field;
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);

        // BasicButtonUI prevents the system Look and Feel
        // from replacing our foreground and background colours.
        button.setUI(new BasicButtonUI());

        button.setFont(BOLD_FONT);
        button.setForeground(WHITE);
        button.setBackground(PRIMARY);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setRolloverEnabled(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(PRIMARY, 9),
                new EmptyBorder(11, 20, 11, 20)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(PRIMARY_DARK);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(PRIMARY);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(PRIMARY_DARK.darker());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(PRIMARY_DARK);
                }
            }
        });

        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);

        button.setUI(new BasicButtonUI());

        button.setFont(BOLD_FONT);
        button.setForeground(PRIMARY);
        button.setBackground(WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setRolloverEnabled(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 9),
                new EmptyBorder(10, 18, 10, 18)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(LIGHT_BLUE);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(WHITE);
            }
        });

        return button;
    }

    public static JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 14),
                new EmptyBorder(24, 24, 24, 24)
        ));
        return panel;
    }

    public static JPanel pagePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));
        return panel;
    }

    private static class RoundedBorder extends AbstractBorder {

        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(
                Component component,
                Graphics graphics,
                int x,
                int y,
                int width,
                int height
        ) {
            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);
            g2.drawRoundRect(
                    x,
                    y,
                    width - 1,
                    height - 1,
                    radius,
                    radius
            );

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component component) {
            return new Insets(5, 7, 5, 7);
        }
    }
}
