package airline.management.system;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import net.proteanit.sql.DbUtils;

public class Payment_Details extends JFrame {

    private final JTextField pnr = Ui.field(16);
    private final JTable table = new JTable();
    private final JLabel status = Ui.caption("Enter a PNR to see the amount, date, and card on file.");

    public Payment_Details() {
        super("Payment details");
        Ui.install();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 620);
        setMinimumSize(new Dimension(820, 500));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.CANVAS);
        root.add(Ui.header("Payment details", "Look up what was paid for a reservation."), BorderLayout.NORTH);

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
        card.setLayout(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.WEST;
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 6, 16);
        card.add(Ui.caption("PNR number"), constraints);
        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 0, 16);
        card.add(pnr, constraints);

        JButton show = Ui.primary("Show payment");
        show.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showPayment();
            }
        });
        pnr.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showPayment();
            }
        });
        constraints.gridx = 1;
        constraints.insets = new Insets(18, 0, 0, 0);
        card.add(show, constraints);

        constraints.gridx = 2;
        constraints.weightx = 1;
        card.add(Box.createHorizontalStrut(1), constraints);
        return card;
    }

    private JComponent results() {
        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(status, BorderLayout.NORTH);
        card.add(Ui.table(table), BorderLayout.CENTER);
        return card;
    }

    private void showPayment() {
        String code = pnr.getText().trim();
        if (code.isEmpty()) {
            status.setText("Enter a PNR number first.");
            return;
        }
        try {
            conn connection = new conn();
            String query = "select pnr_no,paid_amt,pay_date,cheque_no,card_no,ph_no from payment where pnr_no = '"
                    + code + "'";
            ResultSet results = connection.s.executeQuery(query);
            table.setModel(DbUtils.resultSetToTableModel(results));
            Ui.renameColumns(table, new String[] {
                    "PNR", "Amount", "Paid on", "Cheque", "Card", "Phone"
            });
            int rows = table.getRowCount();
            status.setText(rows == 0 ? "No payment is recorded for PNR " + code + "." : "Payment found for PNR " + code + ".");
        } catch (SQLException exception) {
            exception.printStackTrace();
            status.setText("The payment search could not be completed.");
        }
    }

    public static void main(String[] args) {
        Ui.install();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Payment_Details();
            }
        });
    }
}
