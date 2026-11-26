package airline.management.system;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Cancel extends JFrame {

    private final JTextField passenger = Ui.field(18);
    private final JTextField cancellationNo = Ui.field(18);
    private final JTextField cancellationDate = Ui.field(18);
    private final JTextField flightCode = Ui.field(18);

    public Cancel() {
        super("Cancellation");
        Ui.install();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(720, 560);
        setMinimumSize(new Dimension(640, 500));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.CANVAS);
        root.add(Ui.header("Cancellation", "Record a cancelled ticket. This does not delete the original reservation."), BorderLayout.NORTH);
        root.add(Ui.pad(form()), BorderLayout.CENTER);
        setContentPane(root);
        Ui.center(this);
        setVisible(true);
    }

    private JComponent form() {
        JPanel card = Ui.card();
        card.setLayout(new GridBagLayout());

        addRow(card, 0, "Passenger / PNR", passenger);
        addRow(card, 1, "Cancellation number", cancellationNo);
        addRow(card, 2, "Cancellation date", cancellationDate);
        addRow(card, 3, "Flight code", flightCode);

        JLabel note = Ui.caption("Use a date such as 2026-05-05. Sample flight code: f1005.");
        GridBagConstraints noteConstraints = new GridBagConstraints();
        noteConstraints.gridx = 0;
        noteConstraints.gridy = 8;
        noteConstraints.gridwidth = 2;
        noteConstraints.anchor = GridBagConstraints.WEST;
        noteConstraints.insets = new Insets(0, 0, 16, 0);
        card.add(note, noteConstraints);

        JButton cancel = Ui.danger("Cancel ticket");
        cancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                save();
            }
        });
        GridBagConstraints action = new GridBagConstraints();
        action.gridx = 0;
        action.gridy = 9;
        action.gridwidth = 2;
        action.anchor = GridBagConstraints.WEST;
        card.add(cancel, action);

        GridBagConstraints filler = new GridBagConstraints();
        filler.gridx = 0;
        filler.gridy = 10;
        filler.weighty = 1;
        card.add(Box.createVerticalGlue(), filler);
        return card;
    }

    private void addRow(JPanel card, int row, String label, JComponent field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row * 2;
        labelConstraints.gridwidth = 2;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(0, 0, 6, 0);
        card.add(Ui.caption(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 0;
        fieldConstraints.gridy = row * 2 + 1;
        fieldConstraints.gridwidth = 2;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(0, 0, 14, 0);
        card.add(field, fieldConstraints);
    }

    private void save() {
        String passengerNo = passenger.getText().trim();
        String number = cancellationNo.getText().trim();
        String date = cancellationDate.getText().trim();
        String flight = flightCode.getText().trim();

        if (passengerNo.isEmpty() || number.isEmpty() || date.isEmpty() || flight.isEmpty()) {
            Ui.warn(this, "Fill in every field before cancelling.");
            return;
        }

        try {
            conn connection = new conn();
            String query = "INSERT INTO cancellation (pnr_no, cancellation_no, cancellation_date, fli_code) values('"
                    + passengerNo + "', '" + number + "', '" + date + "', '" + flight + "')";
            connection.s.executeUpdate(query);
            Ui.info(this, "Ticket cancelled.");
            dispose();
        } catch (Exception exception) {
            exception.printStackTrace();
            Ui.warn(this, "The cancellation could not be saved.");
        }
    }

    public static void main(String[] args) {
        Ui.install();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Cancel();
            }
        });
    }
}
