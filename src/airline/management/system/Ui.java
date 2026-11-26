package airline.management.system;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

/** Shared colors, type, and controls for the reservation screens. */
public final class Ui {

    static final Color NAVY = new Color(12, 35, 64);
    static final Color NAVY_MID = new Color(18, 58, 102);
    static final Color INK = new Color(22, 32, 48);
    static final Color MUTED = new Color(96, 110, 128);
    static final Color LINE = new Color(220, 227, 235);
    static final Color CANVAS = new Color(241, 245, 249);
    static final Color CARD = Color.WHITE;
    static final Color TEAL = new Color(13, 132, 138);
    static final Color GOLD = new Color(201, 154, 62);
    static final Color DANGER = new Color(176, 52, 52);
    static final Color SOFT = new Color(232, 244, 245);

    private static boolean installed;

    private Ui() {}

    static void install() {
        if (installed) {
            return;
        }
        installed = true;
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // The system look stays in place if Nimbus is unavailable.
        }
        UIManager.put("control", CANVAS);
        UIManager.put("nimbusBase", NAVY);
        UIManager.put("nimbusBlueGrey", new Color(210, 218, 226));
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 14));
        UIManager.put("Button.font", font(Font.BOLD, 13));
    }

    static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    static void center(Window window) {
        window.setLocationRelativeTo(null);
    }

    static JFrame frame(String title, int width, int height) {
        install();
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(width, height);
        frame.setMinimumSize(new Dimension(Math.max(720, width - 160), Math.max(480, height - 120)));
        frame.getContentPane().setBackground(CANVAS);
        frame.getContentPane().setLayout(new BorderLayout());
        return frame;
    }

    static JPanel header(String title, String subtitle) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(NAVY);
        bar.setBorder(new EmptyBorder(22, 28, 20, 28));

        JLabel heading = new JLabel(title);
        heading.setForeground(Color.WHITE);
        heading.setFont(font(Font.BOLD, 22));

        JLabel detail = new JLabel(subtitle);
        detail.setForeground(new Color(186, 206, 224));
        detail.setFont(font(Font.PLAIN, 13));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(heading);
        text.add(Box.createVerticalStrut(4));
        text.add(detail);

        JPanel accent = new JPanel();
        accent.setBackground(GOLD);
        accent.setPreferredSize(new Dimension(1, 3));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(NAVY);
        bar.add(text, BorderLayout.WEST);
        wrap.add(bar, BorderLayout.CENTER);
        wrap.add(accent, BorderLayout.SOUTH);
        return wrap;
    }

    static JPanel pad(JComponent inner) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(22, 22, 22, 22));
        panel.add(inner, BorderLayout.CENTER);
        return panel;
    }

    static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 32, 56, 16));
                g2.fillRoundRect(2, 5, getWidth() - 4, getHeight() - 6, 18, 18);
                Color fill = Boolean.TRUE.equals(getClientProperty("hover")) ? new Color(247, 251, 252) : CARD;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 5, 16, 16);
                g2.setColor(LINE);
                g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 6, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(22, 22, 22, 22));
        return panel;
    }

    static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, 13));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    static JLabel title(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, size));
        label.setForeground(INK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        styleField(field);
        return field;
    }

    static JPasswordField password() {
        JPasswordField field = new JPasswordField();
        styleField(field);
        return field;
    }

    static void styleField(JTextField field) {
        field.setFont(font(Font.PLAIN, 15));
        field.setForeground(INK);
        field.setBackground(Color.WHITE);
        field.setCaretColor(NAVY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                new EmptyBorder(8, 12, 8, 12)));
        field.setPreferredSize(new Dimension(240, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    static void styleCombo(JComboBox<?> combo) {
        combo.setFont(font(Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setForeground(INK);
        combo.setPreferredSize(new Dimension(220, 40));
    }

    static JButton primary(String text) {
        return button(text, TEAL, Color.WHITE, false);
    }

    static JButton secondary(String text) {
        return button(text, CARD, NAVY, true);
    }

    static JButton ghost(String text) {
        return button(text, new Color(255, 255, 255, 0), Color.WHITE, true);
    }

    static JButton danger(String text) {
        return button(text, DANGER, Color.WHITE, false);
    }

    static JButton button(final String text, final Color fill, final Color ink, final boolean outline) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean onDark = Color.WHITE.equals(ink);
                Color color = fill;
                if (getModel().isPressed()) {
                    color = onDark ? new Color(255, 255, 255, 48) : fill.darker();
                } else if (getModel().isRollover()) {
                    color = onDark ? new Color(255, 255, 255, 28) : (outline ? SOFT : blend(fill, Color.WHITE, 0.12f));
                }
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                if (outline) {
                    g2.setColor(ink.equals(Color.WHITE) ? new Color(255, 255, 255, 90) : LINE);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(font(Font.BOLD, 14));
        button.setForeground(ink);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        button.setPreferredSize(new Dimension(140, 42));
        return button;
    }

    static void stretch(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension preferred = component.getPreferredSize();
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
    }

    static JScrollPane table(JTable table) {
        table.setFont(font(Font.PLAIN, 13));
        table.setForeground(INK);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(LINE);
        table.setSelectionBackground(SOFT);
        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(Color.WHITE);

        DefaultTableCellRenderer cells = new DefaultTableCellRenderer();
        cells.setBorder(new EmptyBorder(0, 12, 0, 12));
        table.setDefaultRenderer(Object.class, cells);

        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                    boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(source, value, selected, focus, row, column);
                label.setFont(font(Font.BOLD, 12));
                label.setForeground(MUTED);
                label.setBackground(new Color(246, 248, 251));
                label.setBorder(new EmptyBorder(10, 12, 10, 12));
                label.setOpaque(true);
                return label;
            }
        });
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createLineBorder(LINE));
        pane.getViewport().setBackground(Color.WHITE);
        return pane;
    }

    static void renameColumns(JTable table, String[] names) {
        for (int i = 0; i < names.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderValue(names[i]);
        }
        table.getTableHeader().repaint();
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Philippine Airline", JOptionPane.INFORMATION_MESSAGE);
    }

    static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Philippine Airline", JOptionPane.WARNING_MESSAGE);
    }

    static Image resource(String path) {
        java.net.URL url = ClassLoader.getSystemResource(path);
        if (url == null) {
            return null;
        }
        return new ImageIcon(url).getImage();
    }

    private static Color blend(Color base, Color extra, float amount) {
        int red = (int) (base.getRed() * (1 - amount) + extra.getRed() * amount);
        int green = (int) (base.getGreen() * (1 - amount) + extra.getGreen() * amount);
        int blue = (int) (base.getBlue() * (1 - amount) + extra.getBlue() * amount);
        return new Color(red, green, blue);
    }
}
