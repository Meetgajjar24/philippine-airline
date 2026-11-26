package airline.management.system;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Mainframe extends JFrame {

    public Mainframe() {
        this("staff");
    }

    public Mainframe(String username) {
        super("Philippine Airline");
        Ui.install();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(1020, 640));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.CANVAS);
        root.add(sidebar(), BorderLayout.WEST);
        root.add(home(username), BorderLayout.CENTER);
        setContentPane(root);
        Ui.center(this);
        setVisible(true);
    }

    private JComponent sidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Ui.NAVY);
        side.setPreferredSize(new Dimension(250, 0));
        side.setBorder(new EmptyBorder(28, 24, 24, 24));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));

        JLabel mark = new JLabel("PHILIPPINE AIRLINE");
        mark.setForeground(Ui.GOLD);
        mark.setFont(Ui.font(Font.BOLD, 12));
        mark.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desk = new JLabel("Reservation desk");
        desk.setForeground(Color.WHITE);
        desk.setFont(Ui.font(Font.BOLD, 22));
        desk.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel note = new JLabel("<html>Five tools for the<br>daily flight board.</html>");
        note.setForeground(new Color(176, 196, 216));
        note.setFont(Ui.font(Font.PLAIN, 13));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(mark);
        brand.add(Box.createVerticalStrut(14));
        brand.add(desk);
        brand.add(Box.createVerticalStrut(10));
        brand.add(note);

        JButton signOut = Ui.ghost("Sign out");
        signOut.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                dispose();
                new Login();
            }
        });

        side.add(brand, BorderLayout.NORTH);
        side.add(signOut, BorderLayout.SOUTH);
        return side;
    }

    private JComponent home(String username) {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(28, 28, 28, 28));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel hello = Ui.title("Welcome, " + displayName(username), 28);
        JLabel line = Ui.caption("Your home in the sky. Choose a task to begin.");
        heading.add(hello);
        heading.add(Box.createVerticalStrut(6));
        heading.add(line);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(hero(), BorderLayout.NORTH);
        body.add(actions(), BorderLayout.CENTER);

        page.add(heading, BorderLayout.NORTH);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JComponent hero() {
        JPanel hero = new JPanel(new BorderLayout()) {
            private final Image plane = Ui.resource("airline/management/system/icon/logo.jpg");

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (plane == null) {
                    return;
                }
                int imageWidth = plane.getWidth(this);
                int imageHeight = plane.getHeight(this);
                if (imageWidth <= 0 || imageHeight <= 0) {
                    return;
                }
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setClip(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                double scale = Math.max(getWidth() / (double) imageWidth, getHeight() / (double) imageHeight);
                int width = (int) Math.ceil(imageWidth * scale);
                int height = (int) Math.ceil(imageHeight * scale);
                int x = (getWidth() - width) / 2;
                int y = (getHeight() - height) / 2;
                g.drawImage(plane, x, y, width, height, this);
                g.setPaint(new GradientPaint(0, 0, new Color(12, 35, 64, 150), getWidth(), 0, new Color(12, 35, 64, 20)));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setPreferredSize(new Dimension(0, 210));
        hero.setBorder(new EmptyBorder(28, 32, 28, 32));

        JLabel kicker = new JLabel("TODAY'S BOARD");
        kicker.setForeground(Ui.GOLD);
        kicker.setFont(Ui.font(Font.BOLD, 12));
        JLabel title = new JLabel("Flights, guests, and payments.");
        title.setForeground(Color.WHITE);
        title.setFont(Ui.font(Font.BOLD, 26));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        kicker.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(kicker);
        text.add(Box.createVerticalStrut(8));
        text.add(title);
        hero.add(text, BorderLayout.SOUTH);
        return hero;
    }

    private JComponent actions() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
        grid.setOpaque(false);
        grid.add(action("Flight information", "Look up a flight code, route, and cabin.", new Runnable() {
            public void run() {
                new Flight_Info();
            }
        }));
        grid.add(action("Add customer", "Register a passenger against a flight code.", new Runnable() {
            public void run() {
                new Add_Customer();
            }
        }));
        grid.add(action("Journey details", "Find reservations between two cities.", new Runnable() {
            public void run() {
                new Journey_Details();
            }
        }));
        grid.add(action("Payment details", "Review the amount paid for a PNR.", new Runnable() {
            public void run() {
                new Payment_Details();
            }
        }));
        grid.add(action("Cancellation", "Record a cancelled ticket.", new Runnable() {
            public void run() {
                new Cancel();
            }
        }));
        grid.add(quietCard());
        return grid;
    }

    private JComponent action(String name, String detail, final Runnable open) {
        final JPanel card = Ui.card();
        card.setLayout(new BorderLayout());
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel mark = new JPanel();
        mark.setBackground(Ui.TEAL);
        mark.setPreferredSize(new Dimension(36, 4));

        JLabel title = Ui.title(name, 16);
        JLabel body = new JLabel("<html><body style='width:180px'>" + detail + "</body></html>");
        body.setFont(Ui.font(Font.PLAIN, 13));
        body.setForeground(Ui.MUTED);

        JLabel go = new JLabel("Open");
        go.setFont(Ui.font(Font.BOLD, 13));
        go.setForeground(Ui.TEAL);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.setAlignmentX(Component.LEFT_ALIGNMENT);
        go.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(title);
        text.add(Box.createVerticalStrut(8));
        text.add(body);
        text.add(Box.createVerticalGlue());
        text.add(go);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        top.add(mark);

        card.add(top, BorderLayout.NORTH);
        card.add(text, BorderLayout.CENTER);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                open.run();
            }

            @Override
            public void mouseEntered(MouseEvent event) {
                card.putClientProperty("hover", Boolean.TRUE);
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                card.putClientProperty("hover", Boolean.FALSE);
                card.repaint();
            }
        });
        return card;
    }

    private JComponent quietCard() {
        JPanel card = Ui.card();
        card.setLayout(new BorderLayout());
        JLabel title = Ui.title("Sample flight", 16);
        JLabel body = new JLabel("<html>Flight <b>f1005</b> runs from the Philippines to the United States. PNR <b>11</b> is already on file.</html>");
        body.setFont(Ui.font(Font.PLAIN, 13));
        body.setForeground(Ui.MUTED);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(title);
        text.add(Box.createVerticalStrut(8));
        text.add(body);
        card.add(text, BorderLayout.NORTH);
        return card;
    }

    private static String displayName(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "staff";
        }
        String trimmed = username.trim();
        return Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1);
    }

    public static void main(String[] args) {
        Ui.install();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Mainframe();
            }
        });
    }
}
