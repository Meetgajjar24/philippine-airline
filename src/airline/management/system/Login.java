package airline.management.system;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Login extends JFrame {

    private final JTextField username = Ui.field(18);
    private final JPasswordField password = Ui.password();
    private final JLabel error = new JLabel(" ");

    public Login() {
        super("Philippine Airline");
        Ui.install();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setMinimumSize(new Dimension(860, 620));
        setContentPane(build());
        Ui.center(this);
        setVisible(true);
        username.requestFocusInWindow();
    }

    private JComponent build() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(new BrandPanel(), BorderLayout.WEST);
        root.add(form(), BorderLayout.CENTER);
        return root;
    }

    private JComponent form() {
        JPanel canvas = new JPanel(new GridBagLayout());
        canvas.setBackground(Ui.CANVAS);

        JPanel card = Ui.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(400, 500));
        card.setMaximumSize(new Dimension(400, 540));

        JLabel welcome = Ui.title("Welcome back", 28);
        JLabel hint = Ui.caption("Staff sign in, or continue as a passenger to book a flight.");
        error.setFont(Ui.font(Font.PLAIN, 13));
        error.setForeground(Ui.DANGER);
        error.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton signIn = Ui.primary("Sign in");
        JButton passenger = Ui.secondary("Continue as passenger");
        JButton clear = Ui.secondary("Clear");
        Ui.stretch(signIn);
        Ui.stretch(passenger);
        Ui.stretch(clear);
        passenger.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                new PassengerDesk();
                dispose();
            }
        });
        signIn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                signIn();
            }
        });
        clear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                username.setText("");
                password.setText("");
                error.setText(" ");
                username.requestFocusInWindow();
            }
        });

        Action submit = new AbstractAction() {
            public void actionPerformed(ActionEvent event) {
                signIn();
            }
        };
        username.addActionListener(submit);
        password.addActionListener(submit);

        JLabel staff = Ui.caption("Staff access  ·  admin / admin");

        card.add(welcome);
        card.add(Box.createVerticalStrut(8));
        card.add(hint);
        card.add(Box.createVerticalStrut(22));
        card.add(Ui.caption("Username"));
        card.add(Box.createVerticalStrut(6));
        card.add(username);
        card.add(Box.createVerticalStrut(14));
        card.add(Ui.caption("Password"));
        card.add(Box.createVerticalStrut(6));
        card.add(password);
        card.add(Box.createVerticalStrut(8));
        card.add(error);
        card.add(Box.createVerticalStrut(8));
        card.add(signIn);
        card.add(Box.createVerticalStrut(10));
        card.add(passenger);
        card.add(Box.createVerticalStrut(10));
        card.add(clear);
        card.add(Box.createVerticalStrut(18));
        card.add(staff);

        canvas.add(card);
        return canvas;
    }

    private void signIn() {
        String name = username.getText().trim();
        String secret = new String(password.getPassword());
        if (name.isEmpty() || secret.isEmpty()) {
            error.setText("Enter both username and password.");
            return;
        }

        try {
            conn connection = new conn();
            if (connection.s == null) {
                error.setText("The reservation database is not reachable.");
                return;
            }
            String query = "select * from login where username = '" + name + "' and password = '" + secret + "'";
            ResultSet results = connection.s.executeQuery(query);
            if (results.next()) {
                new Mainframe(name);
                dispose();
            } else {
                error.setText("That username and password do not match.");
                password.setText("");
            }
        } catch (Exception exception) {
            error.setText("Sign-in failed. Check the database and try again.");
        }
    }

    public static void main(String[] args) {
        Ui.install();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Login();
            }
        });
    }

    private static final class BrandPanel extends JPanel {
        private final Image plane = Ui.resource("airline/management/system/icon/front.jpg");

        BrandPanel() {
            setPreferredSize(new Dimension(440, 0));
            setLayout(new BorderLayout());

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            text.setBorder(new EmptyBorder(64, 40, 24, 40));

            JLabel mark = new JLabel("PHILIPPINE AIRLINE");
            mark.setForeground(Ui.GOLD);
            mark.setFont(Ui.font(Font.BOLD, 13));
            mark.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel headline = new JLabel("<html>Your home<br>in the sky.</html>");
            headline.setForeground(Color.WHITE);
            headline.setFont(Ui.font(Font.BOLD, 40));
            headline.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel copy = new JLabel("<html>Reservations, journeys, and payments<br>in one quiet desk for the staff.</html>");
            copy.setForeground(new Color(198, 214, 230));
            copy.setFont(Ui.font(Font.PLAIN, 15));
            copy.setAlignmentX(Component.LEFT_ALIGNMENT);

            text.add(mark);
            text.add(Box.createVerticalStrut(18));
            text.add(headline);
            text.add(Box.createVerticalStrut(16));
            text.add(copy);
            add(text, BorderLayout.NORTH);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint paint = new GradientPaint(0, 0, Ui.NAVY, 0, getHeight(), Ui.NAVY_MID);
            g.setPaint(paint);
            g.fillRect(0, 0, getWidth(), getHeight());
            if (plane != null) {
                int imageWidth = plane.getWidth(this);
                int imageHeight = plane.getHeight(this);
                if (imageWidth > 0 && imageHeight > 0) {
                    int band = (int) (getHeight() * 0.46);
                    double scale = Math.max(getWidth() / (double) imageWidth, band / (double) imageHeight);
                    int width = (int) Math.ceil(imageWidth * scale);
                    int height = (int) Math.ceil(imageHeight * scale);
                    int x = (getWidth() - width) / 2;
                    int y = getHeight() - height + 30;
                    g.setClip(0, getHeight() - band, getWidth(), band);
                    g.drawImage(plane, x, y, width, height, this);
                    g.setClip(null);
                    GradientPaint fade = new GradientPaint(0, getHeight() - band, new Color(12, 35, 64, 230),
                            0, getHeight() - band + 80, new Color(12, 35, 64, 0));
                    g.setPaint(fade);
                    g.fillRect(0, getHeight() - band, getWidth(), 90);
                }
            }
            g.dispose();
        }
    }
}
