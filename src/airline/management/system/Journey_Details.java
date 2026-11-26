package airline.management.system;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import net.proteanit.sql.DbUtils;

public class Journey_Details extends JFrame {

    private final JTable table = new JTable();
    private final JLabel status = Ui.caption("Choose a source and destination, then show matching journeys.");
    private final JComboBox<String> source = new JComboBox<String>(cities());
    private final JComboBox<String> destination = new JComboBox<String>(cities());

    public Journey_Details() {
        super("Journey details");
        Ui.install();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 640);
        setMinimumSize(new Dimension(820, 520));

        Ui.styleCombo(source);
        Ui.styleCombo(destination);
        destination.setSelectedIndex(3);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.CANVAS);
        root.add(Ui.header("Journey details", "Find reservations that fly between two cities."), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(filters(), BorderLayout.NORTH);
        body.add(results(), BorderLayout.CENTER);
        root.add(Ui.pad(body), BorderLayout.CENTER);
        setContentPane(root);
        Ui.center(this);
        setVisible(true);
    }

    private JComponent filters() {
        JPanel card = Ui.card();
        card.setLayout(new GridBagLayout());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(0, 0, 6, 18);
        constraints.gridx = 0;
        constraints.gridy = 0;
        card.add(Ui.caption("Source"), constraints);
        constraints.gridx = 1;
        card.add(Ui.caption("Destination"), constraints);

        constraints.gridy = 1;
        constraints.gridx = 0;
        constraints.insets = new Insets(0, 0, 0, 18);
        card.add(source, constraints);
        constraints.gridx = 1;
        card.add(destination, constraints);

        JButton show = Ui.primary("Show journeys");
        show.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showJourneys();
            }
        });
        constraints.gridx = 2;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        constraints.insets = new Insets(16, 0, 0, 0);
        card.add(show, constraints);
        return card;
    }

    private JComponent results() {
        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(status, BorderLayout.NORTH);
        card.add(Ui.table(table), BorderLayout.CENTER);
        return card;
    }

    private void showJourneys() {
        String from = (String) source.getSelectedItem();
        String to = (String) destination.getSelectedItem();
        if (from != null && from.equals(to)) {
            status.setText("Choose two different cities.");
            return;
        }
        try {
            conn connection = new conn();
            String query = "select pnr_no,ticket_id,f_code,jny_date,jny_time,src,dst from reservation where src = '"
                    + from + "' and dst = '" + to + "'";
            ResultSet results = connection.s.executeQuery(query);
            table.setModel(DbUtils.resultSetToTableModel(results));
            Ui.renameColumns(table, new String[] {
                    "PNR", "Ticket", "Flight", "Date", "Time", "From", "To"
            });
            int rows = table.getRowCount();
            if (rows == 0) {
                status.setText("No journeys between " + from + " and " + to + ".");
            } else {
                status.setText(rows + " journey" + (rows == 1 ? "" : "s") + " from " + from + " to " + to + ".");
            }
        } catch (Exception exception) {
            status.setText("The journey search could not be completed.");
        }
    }

    private static String[] cities() {
        return new String[] {"Philippines", "China", "Russia", "United States", "Australia", "Saudi Arabia"};
    }

    public static void main(String[] args) {
        Ui.install();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Journey_Details();
            }
        });
    }
}
