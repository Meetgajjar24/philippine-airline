package airline.management.system;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import net.proteanit.sql.DbUtils;

public class Flight_Info extends JFrame {

    private final JTable table = new JTable();
    private final JTextField code = Ui.field(16);
    private final JLabel status = Ui.caption("Enter a flight code, then show the route and cabins.");

    public Flight_Info() {
        super("Flight information");
        Ui.install();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 640);
        setMinimumSize(new Dimension(820, 520));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.CANVAS);
        root.add(Ui.header("Flight information", "Search by flight code to see the route and cabin classes."), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(search(), BorderLayout.NORTH);
        body.add(results(), BorderLayout.CENTER);
        root.add(Ui.pad(body), BorderLayout.CENTER);
        setContentPane(root);
        Ui.center(this);
        setVisible(true);
    }

    private JComponent search() {
        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(16, 0));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 0, 12);
        fields.add(Ui.caption("Flight code"), constraints);
        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.insets = new Insets(6, 0, 0, 12);
        fields.add(code, constraints);

        JButton show = Ui.primary("Show flight");
        show.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showFlight();
            }
        });
        code.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showFlight();
            }
        });

        JPanel action = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 18));
        action.setOpaque(false);
        action.add(show);

        card.add(fields, BorderLayout.WEST);
        card.add(action, BorderLayout.CENTER);
        return card;
    }

    private JComponent results() {
        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(status, BorderLayout.NORTH);
        card.add(Ui.table(table), BorderLayout.CENTER);
        return card;
    }

    private void showFlight() {
        String flightCode = code.getText().trim();
        if (flightCode.isEmpty()) {
            status.setText("Enter a flight code first.");
            return;
        }
        try {
            conn connection = new conn();
            String query = "select f_code,f_name,src,dst,capacity,class_code,class_name from flight, sector where f_code = '"
                    + flightCode + "' and flight_code = f_code";
            ResultSet results = connection.s.executeQuery(query);
            table.setModel(DbUtils.resultSetToTableModel(results));
            Ui.renameColumns(table, new String[] {
                    "Flight code", "Flight name", "From", "To", "Capacity", "Class code", "Class"
            });
            int rows = table.getRowCount();
            status.setText(rows == 0 ? "No flight matched that code." : rows + " cabin row" + (rows == 1 ? "" : "s") + " found.");
        } catch (SQLException exception) {
            exception.printStackTrace();
            status.setText("The flight search could not be completed.");
        }
    }

    public static void main(String[] args) {
        Ui.install();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Flight_Info();
            }
        });
    }
}
