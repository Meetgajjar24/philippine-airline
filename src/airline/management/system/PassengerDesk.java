package airline.management.system;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import net.proteanit.sql.DbUtils;

/** Passenger-facing desk: search, book, pay, and review a trip. */
public class PassengerDesk extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final JComboBox<String> fromCity = new JComboBox<String>(cities());
    private final JComboBox<String> toCity = new JComboBox<String>(cities());
    private final JTable flights = new JTable();
    private final JLabel flightStatus = Ui.caption("Choose two cities, then search.");
    private final JLabel selectedFlight = Ui.title("No flight selected", 15);

    private final JTextField traveler = Ui.field(16);
    private final JTextField passport = Ui.field(16);
    private final JTextField phone = Ui.field(16);
    private final JTextField nationality = Ui.field(16);
    private final JTextField address = Ui.field(16);
    private final JTextField travelDate = Ui.field(12);
    private final JComboBox<String> travelTime = new JComboBox<String>(new String[] {
            "6:00 AM", "9:00 AM", "1:00 PM", "6:00 PM", "10:00 PM"
    });
    private final JRadioButton male = new JRadioButton("Male", true);
    private final JRadioButton female = new JRadioButton("Female");

    private final JTextField bookingPnr = Ui.field(14);
    private final JLabel bookingStatus = Ui.caption("Enter the PNR from your confirmation.");
    private final JPanel bookingSummary = new JPanel();

    private final JTextField payPnr = Ui.field(14);
    private final JTextField amount = Ui.field(10);
    private final JTextField cardNumber = Ui.field(16);
    private final JLabel payStatus = Ui.caption("Pay the fare for a booking you already hold.");

    private final JTextField cancelPnr = Ui.field(14);
    private final JLabel cancelStatus = Ui.caption("Cancelling keeps a record. It does not erase the original booking.");

    private JButton bookNav;
    private JButton tripNav;
    private JButton payNav;
    private JButton cancelNav;

    public PassengerDesk() {
        super("Philippine Airline");
        Ui.install();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(1020, 660));
        ensureRoutes();

        toCity.setSelectedIndex(3);
        Ui.styleCombo(fromCity);
        Ui.styleCombo(toCity);
        Ui.styleCombo(travelTime);
        travelDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        amount.setText("1000");
        styleRadio(male);
        styleRadio(female);
        ButtonGroup genders = new ButtonGroup();
        genders.add(male);
        genders.add(female);

        bookingSummary.setOpaque(false);
        bookingSummary.setLayout(new BorderLayout());
        bookingSummary.add(Ui.caption("Your trip details appear here."), BorderLayout.NORTH);

        pages.setOpaque(false);
        pages.add(bookPage(), "book");
        pages.add(tripPage(), "trip");
        pages.add(payPage(), "pay");
        pages.add(cancelPage(), "cancel");

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.CANVAS);
        root.add(sidebar(), BorderLayout.WEST);
        root.add(pages, BorderLayout.CENTER);
        setContentPane(root);
        showPage("book");
        Ui.center(this);
        setVisible(true);
    }

    private JComponent sidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Ui.NAVY);
        side.setPreferredSize(new Dimension(250, 0));
        side.setBorder(new EmptyBorder(28, 22, 22, 22));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel mark = new JLabel("PHILIPPINE AIRLINE");
        mark.setForeground(Ui.GOLD);
        mark.setFont(Ui.font(Font.BOLD, 12));
        mark.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel desk = new JLabel("Passenger");
        desk.setForeground(Color.WHITE);
        desk.setFont(Ui.font(Font.BOLD, 26));
        desk.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel note = new JLabel("<html>Search a route, book a seat,<br>then pay or review the trip.</html>");
        note.setForeground(new Color(176, 196, 216));
        note.setFont(Ui.font(Font.PLAIN, 13));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(mark);
        brand.add(Box.createVerticalStrut(14));
        brand.add(desk);
        brand.add(Box.createVerticalStrut(10));
        brand.add(note);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        bookNav = navButton("Book a flight", "book");
        tripNav = navButton("My booking", "trip");
        payNav = navButton("Pay", "pay");
        cancelNav = navButton("Cancel trip", "cancel");
        nav.add(bookNav);
        nav.add(Box.createVerticalStrut(8));
        nav.add(tripNav);
        nav.add(Box.createVerticalStrut(8));
        nav.add(payNav);
        nav.add(Box.createVerticalStrut(8));
        nav.add(cancelNav);
        nav.add(Box.createVerticalGlue());

        JButton staff = Ui.ghost("Staff sign in");
        staff.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                dispose();
                new Login();
            }
        });

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(28, 0, 16, 0));
        center.add(nav, BorderLayout.NORTH);

        side.add(brand, BorderLayout.NORTH);
        side.add(center, BorderLayout.CENTER);
        side.add(staff, BorderLayout.SOUTH);
        return side;
    }

    private JButton navButton(final String label, final String page) {
        JButton button = Ui.ghost(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        Ui.stretch(button);
        button.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                showPage(page);
            }
        });
        return button;
    }

    private void showPage(String page) {
        cards.show(pages, page);
        mark(bookNav, "book".equals(page));
        mark(tripNav, "trip".equals(page));
        mark(payNav, "pay".equals(page));
        mark(cancelNav, "cancel".equals(page));
    }

    private void mark(JButton button, boolean selected) {
        button.setForeground(selected ? Ui.GOLD : Color.WHITE);
    }

    private JComponent bookPage() {
        JPanel page = pageShell();
        page.add(Ui.header("Book a flight", "Find a route, then add the traveler. You will receive a PNR."), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        JPanel search = Ui.card();
        search.setLayout(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 6, 16);
        constraints.gridx = 0;
        constraints.gridy = 0;
        search.add(Ui.caption("From"), constraints);
        constraints.gridx = 1;
        search.add(Ui.caption("To"), constraints);
        constraints.gridy = 1;
        constraints.gridx = 0;
        constraints.insets = new Insets(0, 0, 0, 16);
        search.add(fromCity, constraints);
        constraints.gridx = 1;
        search.add(toCity, constraints);
        JButton find = Ui.primary("Search");
        find.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                searchFlights();
            }
        });
        constraints.gridx = 2;
        constraints.insets = new Insets(16, 0, 0, 0);
        search.add(find, constraints);

        JPanel results = Ui.card();
        results.setLayout(new BorderLayout(0, 10));
        results.add(flightStatus, BorderLayout.NORTH);
        results.add(Ui.table(flights), BorderLayout.CENTER);
        flights.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        flights.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    rememberSelection();
                }
            }
        });

        JPanel form = Ui.card();
        form.setLayout(new BorderLayout(0, 12));
        form.add(selectedFlight, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        put(grid, 0, "Full name", traveler, "Passport number", passport);
        put(grid, 1, "Phone", phone, "Nationality", nationality);
        put(grid, 2, "Address", address, "Travel date", travelDate);
        put(grid, 3, "Departure", travelTime, "Gender", genderRow());
        form.add(grid, BorderLayout.CENTER);

        JButton book = Ui.primary("Confirm booking");
        book.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                book();
            }
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.add(book);
        form.add(actions, BorderLayout.SOUTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 14, 0));
        lower.setOpaque(false);
        lower.add(results);
        lower.add(form);

        body.add(search, BorderLayout.NORTH);
        body.add(lower, BorderLayout.CENTER);
        page.add(Ui.pad(body), BorderLayout.CENTER);
        return page;
    }

    private JComponent tripPage() {
        JPanel page = pageShell();
        page.add(Ui.header("My booking", "Look up a trip with the PNR printed on your confirmation."), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(lookupBar(bookingPnr, "PNR", "Find booking", new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                findBooking();
            }
        }), BorderLayout.NORTH);

        JPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(bookingStatus, BorderLayout.NORTH);
        card.add(bookingSummary, BorderLayout.CENTER);
        body.add(card, BorderLayout.CENTER);
        page.add(Ui.pad(body), BorderLayout.CENTER);
        return page;
    }

    private JComponent payPage() {
        JPanel page = pageShell();
        page.add(Ui.header("Pay", "Settle the fare for a PNR. The sample fare is 1000."), BorderLayout.NORTH);
        JPanel card = Ui.card();
        card.setLayout(new GridBagLayout());
        stack(card, 0, "PNR", payPnr);
        stack(card, 1, "Amount", amount);
        stack(card, 2, "Card number", cardNumber);
        GridBagConstraints note = span(6);
        card.add(payStatus, note);
        JButton pay = Ui.primary("Pay now");
        pay.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                pay();
            }
        });
        GridBagConstraints action = span(7);
        action.insets = new Insets(8, 0, 0, 0);
        card.add(pay, action);
        page.add(Ui.pad(card), BorderLayout.CENTER);
        return page;
    }

    private JComponent cancelPage() {
        JPanel page = pageShell();
        page.add(Ui.header("Cancel a trip", "Use the PNR from your confirmation. We record the cancellation."), BorderLayout.NORTH);
        JPanel card = Ui.card();
        card.setLayout(new GridBagLayout());
        stack(card, 0, "PNR", cancelPnr);
        GridBagConstraints note = span(2);
        card.add(cancelStatus, note);
        JButton cancel = Ui.danger("Cancel this trip");
        cancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                cancelTrip();
            }
        });
        GridBagConstraints action = span(3);
        action.insets = new Insets(8, 0, 0, 0);
        card.add(cancel, action);
        page.add(Ui.pad(card), BorderLayout.CENTER);
        return page;
    }

    private JPanel pageShell() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        return page;
    }

    private JComponent lookupBar(final JTextField field, String label, String action, ActionListener listener) {
        JPanel card = Ui.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.WEST;
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 6, 16);
        card.add(Ui.caption(label), constraints);
        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 0, 16);
        card.add(field, constraints);
        JButton button = Ui.primary(action);
        button.addActionListener(listener);
        field.addActionListener(listener);
        constraints.gridx = 1;
        constraints.insets = new Insets(16, 0, 0, 0);
        card.add(button, constraints);
        constraints.gridx = 2;
        constraints.weightx = 1;
        card.add(Box.createHorizontalStrut(1), constraints);
        return card;
    }

    private void searchFlights() {
        String source = (String) fromCity.getSelectedItem();
        String destination = (String) toCity.getSelectedItem();
        if (source != null && source.equals(destination)) {
            flightStatus.setText("Choose two different cities.");
            return;
        }
        try {
            conn connection = open();
            String query = "select f_code, f_name, src, dst from flight where src = '" + quote(source)
                    + "' and dst = '" + quote(destination) + "'";
            ResultSet results = connection.s.executeQuery(query);
            flights.setModel(DbUtils.resultSetToTableModel(results));
            Ui.renameColumns(flights, new String[] {"Flight", "Name", "From", "To"});
            int rows = flights.getRowCount();
            flightStatus.setText(rows == 0
                    ? "No flights from " + source + " to " + destination + "."
                    : rows + " flight" + (rows == 1 ? "" : "s") + " found. Select one to book.");
            selectedFlight.setText("No flight selected");
        } catch (Exception exception) {
            flightStatus.setText("The search could not be completed.");
        }
    }

    private void rememberSelection() {
        int row = flights.getSelectedRow();
        if (row < 0 || flights.getColumnCount() < 4) {
            return;
        }
        selectedFlight.setText(text(row, 0) + "  ·  " + text(row, 2) + " to " + text(row, 3));
    }

    private void book() {
        int row = flights.getSelectedRow();
        if (row < 0) {
            Ui.warn(this, "Select a flight from the list first.");
            return;
        }
        String name = traveler.getText().trim();
        String passportNo = passport.getText().trim();
        String phoneNo = phone.getText().trim();
        String nation = nationality.getText().trim();
        String home = address.getText().trim();
        String date = travelDate.getText().trim();
        String time = (String) travelTime.getSelectedItem();
        String code = text(row, 0);
        String source = text(row, 2);
        String destination = text(row, 3);
        if (name.isEmpty() || passportNo.isEmpty() || phoneNo.isEmpty() || date.isEmpty()) {
            Ui.warn(this, "Name, passport, phone, and travel date are required.");
            return;
        }
        if (name.length() > 30 || passportNo.length() > 30 || phoneNo.length() > 30) {
            Ui.warn(this, "Name, passport, and phone must be 30 characters or fewer.");
            return;
        }
        String pnr = "P" + String.valueOf(System.currentTimeMillis()).substring(7);
        String ticket = "T" + String.valueOf(System.currentTimeMillis()).substring(8);
        String gender = male.isSelected() ? "male" : "female";
        try {
            conn connection = open();
            connection.s.executeUpdate("INSERT INTO passenger values('" + quote(pnr) + "', '" + quote(home) + "', '"
                    + quote(nation) + "', '" + quote(name) + "', '" + gender + "', '" + quote(phoneNo) + "', '"
                    + quote(passportNo) + "', '" + quote(code) + "')");
            connection.s.executeUpdate("INSERT INTO reservation values('" + quote(pnr) + "', '" + quote(ticket) + "', '"
                    + quote(code) + "', '" + quote(date) + "', '" + quote(time) + "', '" + quote(source) + "', '"
                    + quote(destination) + "')");
            bookingPnr.setText(pnr);
            payPnr.setText(pnr);
            cancelPnr.setText(pnr);
            Ui.info(this, "Booked. Your PNR is " + pnr + " and your ticket is " + ticket + ".");
            showPage("trip");
            findBooking();
        } catch (Exception exception) {
            exception.printStackTrace();
            Ui.warn(this, "The booking could not be saved.");
        }
    }

    private void findBooking() {
        String pnr = bookingPnr.getText().trim();
        if (pnr.isEmpty()) {
            bookingStatus.setText("Enter a PNR first.");
            return;
        }
        try {
            conn connection = open();
            ResultSet trip = connection.s.executeQuery(
                    "select p.name, p.passport_no, p.ph_no, p.nationality, p.address, p.gender, p.fl_code, "
                            + "r.ticket_id, r.jny_date, r.jny_time, r.src, r.dst "
                            + "from passenger p left join reservation r on p.pnr_no = r.pnr_no where p.pnr_no = '"
                            + quote(pnr) + "'");
            if (!trip.next()) {
                bookingStatus.setText("No booking found for " + pnr + ".");
                showSummary(new String[][] {{"PNR", pnr}, {"Status", "Not found"}});
                return;
            }
            String flight = value(trip, "fl_code");
            String ticket = value(trip, "ticket_id");
            showSummary(new String[][] {
                    {"PNR", pnr},
                    {"Passenger", value(trip, "name")},
                    {"Passport", value(trip, "passport_no")},
                    {"Phone", value(trip, "ph_no")},
                    {"Nationality", value(trip, "nationality")},
                    {"Ticket", ticket.isEmpty() ? "Not issued" : ticket},
                    {"Flight", flight},
                    {"Route", blank(value(trip, "src"), "—") + " to " + blank(value(trip, "dst"), "—")},
                    {"Departs", blank(value(trip, "jny_date"), "—") + "  " + blank(value(trip, "jny_time"), "")},
                    {"Payment", paymentLine(connection, pnr)},
                    {"Cancellation", cancellationLine(connection, pnr)}
            });
            bookingStatus.setText("Booking " + pnr + " is on file.");
            payPnr.setText(pnr);
            cancelPnr.setText(pnr);
        } catch (Exception exception) {
            exception.printStackTrace();
            bookingStatus.setText("The booking could not be loaded.");
        }
    }

    private void pay() {
        String pnr = payPnr.getText().trim();
        String paid = amount.getText().trim();
        String cardNo = cardNumber.getText().trim();
        if (pnr.isEmpty() || paid.isEmpty() || cardNo.isEmpty()) {
            payStatus.setText("PNR, amount, and card number are required.");
            return;
        }
        try {
            conn connection = open();
            ResultSet passenger = connection.s.executeQuery(
                    "select ph_no from passenger where pnr_no = '" + quote(pnr) + "'");
            String phoneNo = passenger.next() ? passenger.getString(1) : null;
            passenger.close();
            if (phoneNo == null) {
                payStatus.setText("No booking found for " + pnr + ".");
                return;
            }
            ResultSet existing = connection.s.executeQuery(
                    "select paid_amt from payment where pnr_no = '" + quote(pnr) + "'");
            String alreadyPaid = existing.next() ? existing.getString(1) : null;
            existing.close();
            if (alreadyPaid != null) {
                payStatus.setText("PNR " + pnr + " is already paid (" + alreadyPaid + ").");
                return;
            }
            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            connection.s.executeUpdate("INSERT INTO payment values('" + quote(pnr) + "', '" + quote(phoneNo)
                    + "', '-', '" + quote(cardNo) + "', '" + quote(paid) + "', '" + today + "')");
            payStatus.setText("Payment of " + paid + " recorded for " + pnr + ".");
            bookingPnr.setText(pnr);
            Ui.info(this, "Payment saved for PNR " + pnr + ".");
        } catch (Exception exception) {
            exception.printStackTrace();
            payStatus.setText("The payment could not be saved.");
        }
    }

    private void cancelTrip() {
        String pnr = cancelPnr.getText().trim();
        if (pnr.isEmpty()) {
            cancelStatus.setText("Enter a PNR first.");
            return;
        }
        try {
            conn connection = open();
            ResultSet trip = connection.s.executeQuery(
                    "select fl_code from passenger where pnr_no = '" + quote(pnr) + "'");
            String flight = trip.next() ? trip.getString(1) : null;
            trip.close();
            if (flight == null) {
                cancelStatus.setText("No booking found for " + pnr + ".");
                return;
            }
            ResultSet existing = connection.s.executeQuery(
                    "select cancellation_no from cancellation where pnr_no = '" + quote(pnr) + "'");
            String alreadyCancelled = existing.next() ? existing.getString(1) : null;
            existing.close();
            if (alreadyCancelled != null) {
                cancelStatus.setText("PNR " + pnr + " is already cancelled (" + alreadyCancelled + ").");
                return;
            }
            String number = "C" + String.valueOf(System.currentTimeMillis()).substring(7);
            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            connection.s.executeUpdate(
                    "INSERT INTO cancellation (pnr_no, cancellation_no, cancellation_date, fli_code) values('"
                            + quote(pnr) + "', '" + number + "', '" + today + "', '" + quote(flight) + "')");
            cancelStatus.setText("Cancelled. Reference " + number + ".");
            bookingPnr.setText(pnr);
            Ui.info(this, "Trip cancelled. Reference " + number + ".");
        } catch (Exception exception) {
            exception.printStackTrace();
            cancelStatus.setText("The cancellation could not be saved.");
        }
    }

    private String paymentLine(conn connection, String pnr) throws SQLException {
        ResultSet payment = connection.s.executeQuery(
                "select paid_amt, pay_date from payment where pnr_no = '" + quote(pnr) + "'");
        if (!payment.next()) {
            return "Unpaid";
        }
        return payment.getString(1) + " on " + payment.getString(2);
    }

    private String cancellationLine(conn connection, String pnr) throws SQLException {
        ResultSet cancellation = connection.s.executeQuery(
                "select cancellation_no, cancellation_date from cancellation where pnr_no = '" + quote(pnr) + "'");
        if (!cancellation.next()) {
            return "Active";
        }
        return cancellation.getString(1) + " on " + cancellation.getString(2);
    }

    private void showSummary(String[][] rows) {
        bookingSummary.removeAll();
        JPanel grid = new JPanel(new GridLayout(rows.length, 2, 12, 10));
        grid.setOpaque(false);
        for (int i = 0; i < rows.length; i++) {
            grid.add(Ui.caption(rows[i][0]));
            JLabel value = Ui.title(rows[i][1], 14);
            grid.add(value);
        }
        bookingSummary.add(grid, BorderLayout.NORTH);
        bookingSummary.revalidate();
        bookingSummary.repaint();
    }

    private void ensureRoutes() {
        String[][] routes = {
                {"f2101", "Manila Express", "Philippines", "China"},
                {"f3308", "Pacific Night", "Philippines", "Australia"},
                {"f4412", "Desert Link", "Saudi Arabia", "Philippines"},
                {"f5520", "Northern Route", "China", "Russia"},
                {"f6602", "Harbor Line", "Australia", "United States"}
        };
        try {
            conn connection = open();
            for (int i = 0; i < routes.length; i++) {
                ResultSet existing = connection.s.executeQuery(
                        "select f_code from flight where f_code = '" + routes[i][0] + "'");
                boolean found = existing.next();
                existing.close();
                if (!found) {
                    connection.s.executeUpdate("INSERT INTO flight values('" + routes[i][0] + "', '" + routes[i][1]
                            + "', '" + routes[i][2] + "', '" + routes[i][3] + "')");
                    connection.s.executeUpdate("INSERT INTO sector values('" + routes[i][0] + "', '180', 'C', 'ECONOMY')");
                    connection.s.executeUpdate("INSERT INTO sector values('" + routes[i][0]
                            + "', '24', 'B', 'BUSINESS CLASS')");
                }
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private conn open() {
        conn connection = new conn();
        if (connection.s == null) {
            throw new IllegalStateException("Database is not reachable");
        }
        return connection;
    }

    private static void put(JPanel grid, int row, String leftLabel, JComponent left, String rightLabel, JComponent right) {
        grid.add(Ui.caption(leftLabel), cell(0, row * 2, false));
        grid.add(left, cell(0, row * 2 + 1, true));
        grid.add(Ui.caption(rightLabel), cell(1, row * 2, false));
        grid.add(right, cell(1, row * 2 + 1, true));
    }

    private static GridBagConstraints cell(int column, int row, boolean field) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, column == 0 ? 0 : 16, field ? 12 : 4, 0);
        return constraints;
    }

    private static void stack(JPanel card, int index, String label, JComponent field) {
        GridBagConstraints labelConstraints = span(index * 2);
        labelConstraints.insets = new Insets(index == 0 ? 0 : 4, 0, 6, 0);
        card.add(Ui.caption(label), labelConstraints);
        GridBagConstraints fieldConstraints = span(index * 2 + 1);
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.weightx = 1;
        fieldConstraints.insets = new Insets(0, 0, 8, 0);
        card.add(field, fieldConstraints);
    }

    private static GridBagConstraints span(int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        return constraints;
    }

    private JComponent genderRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        row.setOpaque(false);
        row.add(male);
        row.add(female);
        return row;
    }

    private void styleRadio(JRadioButton button) {
        button.setOpaque(false);
        button.setFont(Ui.font(Font.PLAIN, 14));
        button.setForeground(Ui.INK);
        button.setFocusPainted(false);
    }

    private String text(int row, int column) {
        Object value = flights.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private static String value(ResultSet results, String column) throws SQLException {
        String text = results.getString(column);
        return text == null ? "" : text;
    }

    private static String blank(String text, String fallback) {
        return text == null || text.trim().isEmpty() ? fallback : text;
    }

    private static String quote(String value) {
        return value == null ? "" : value.replace("'", "''");
    }

    private static String[] cities() {
        return new String[] {"Philippines", "China", "Russia", "United States", "Australia", "Saudi Arabia"};
    }

    public static void main(String[] args) {
        Ui.install();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new PassengerDesk();
            }
        });
    }
}
