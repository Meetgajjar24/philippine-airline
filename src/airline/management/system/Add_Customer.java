package airline.management.system;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Add_Customer extends JFrame {

    private final JTextField flightCode = Ui.field(16);
    private final JTextField passport = Ui.field(16);
    private final JTextField pnr = Ui.field(16);
    private final JTextField address = Ui.field(16);
    private final JTextField nationality = Ui.field(16);
    private final JTextField name = Ui.field(16);
    private final JTextField phone = Ui.field(16);
    private final JRadioButton male = new JRadioButton("Male", true);
    private final JRadioButton female = new JRadioButton("Female");

    public Add_Customer() {
        super("Add customer");
        Ui.install();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(860, 640);
        setMinimumSize(new Dimension(760, 560));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.CANVAS);
        root.add(Ui.header("Add customer", "Register a passenger and attach them to a flight code."), BorderLayout.NORTH);
        root.add(Ui.pad(form()), BorderLayout.CENTER);
        setContentPane(root);
        Ui.center(this);
        setVisible(true);
    }

    private JComponent form() {
        JPanel card = Ui.card();
        card.setLayout(new BorderLayout());

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);

        int row = 0;
        row = place(grid, row, "Full name", name, "Passport number", passport);
        row = place(grid, row, "Phone", phone, "Nationality", nationality);
        row = place(grid, row, "Address", address, "PNR number", pnr);
        place(grid, row, "Flight code", flightCode, "Gender", gender());

        ButtonGroup group = new ButtonGroup();
        group.add(male);
        group.add(female);
        styleRadio(male);
        styleRadio(female);

        JButton save = Ui.primary("Save customer");
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                save();
            }
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.setBorder(new javax.swing.border.EmptyBorder(8, 0, 0, 0));
        actions.add(save);

        card.add(grid, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private int place(JPanel grid, int row, String leftLabel, JComponent left, String rightLabel, JComponent right) {
        grid.add(Ui.caption(leftLabel), at(0, row * 2));
        grid.add(left, at(0, row * 2 + 1));
        grid.add(Ui.caption(rightLabel), at(1, row * 2));
        grid.add(right, at(1, row * 2 + 1));
        return row + 1;
    }

    private GridBagConstraints at(int column, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(row % 2 == 0 ? 0 : 0, column == 0 ? 0 : 18, row % 2 == 0 ? 6 : 16, 8);
        return constraints;
    }

    private JComponent gender() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        panel.setOpaque(false);
        panel.add(male);
        panel.add(female);
        return panel;
    }

    private void styleRadio(JRadioButton button) {
        button.setOpaque(false);
        button.setFont(Ui.font(Font.PLAIN, 14));
        button.setForeground(Ui.INK);
        button.setFocusPainted(false);
    }

    private void save() {
        String passportNo = passport.getText().trim();
        String pnrNo = pnr.getText().trim();
        String addressText = address.getText().trim();
        String nationalityText = nationality.getText().trim();
        String person = name.getText().trim();
        String flight = flightCode.getText().trim();
        String phoneNo = phone.getText().trim();
        String gender = male.isSelected() ? "male" : "female";

        if (person.isEmpty() || pnrNo.isEmpty() || flight.isEmpty()) {
            Ui.warn(this, "Name, PNR number, and flight code are required.");
            return;
        }

        try {
            conn connection = new conn();
            String query = "INSERT INTO passenger values( '" + pnrNo + "', '" + addressText + "', '" + nationalityText
                    + "','" + person + "', '" + gender + "', '" + phoneNo + "','" + passportNo + "', '" + flight + "')";
            connection.s.executeUpdate(query);
            Ui.info(this, "Customer added.");
            dispose();
        } catch (Exception exception) {
            exception.printStackTrace();
            Ui.warn(this, "The customer could not be saved.");
        }
    }

    public static void main(String[] args) {
        Ui.install();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Add_Customer();
            }
        });
    }
}
