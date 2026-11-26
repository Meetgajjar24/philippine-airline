package airline.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Small website for the reservation desk. Serves the page and the JSON API. */
public class WebApp {

    static final int PORT = Integer.parseInt(env("PORT", "8090"));
    static final String DB = env("DB_URL", "jdbc:mysql://127.0.0.1:3307/project4?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    static final String DB_USER = env("DB_USER", "root");
    static final String DB_PASSWORD = env("DB_PASSWORD", "");
    static final Path PUBLIC = Paths.get("web", "public");
    static final Map<String, Long> STAFF = new ConcurrentHashMap<String, Long>();

    public static void main(String[] args) throws Exception {
        if (DB.startsWith("jdbc:sqlite")) {
            Class.forName("org.sqlite.JDBC");
        } else {
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        ensureSchema();
        ensureRoutes();
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        server.createContext("/", WebApp::handle);
        server.start();
        System.out.println("Airline site ready at http://127.0.0.1:" + PORT);
    }

    static void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            if (path.startsWith("/api/")) {
                api(exchange, path);
            } else {
                file(exchange, path);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
            send(exchange, 500, map("error", "Something went wrong. Check that the database is running."));
        }
    }

    static void api(HttpExchange exchange, String path) throws Exception {
        String method = exchange.getRequestMethod();
        Map<String, String> query = query(exchange);
        Map<String, String> body = "POST".equals(method) ? jsonObject(readBody(exchange)) : new LinkedHashMap<String, String>();

        if ("/api/login".equals(path) && "POST".equals(method)) {
            login(exchange, body);
        } else if ("/api/flights".equals(path)) {
            flights(exchange, query);
        } else if ("/api/book".equals(path) && "POST".equals(method)) {
            book(exchange, body);
        } else if ("/api/booking".equals(path)) {
            booking(exchange, query);
        } else if ("/api/pay".equals(path) && "POST".equals(method)) {
            pay(exchange, body);
        } else if ("/api/cancel".equals(path) && "POST".equals(method)) {
            cancelPassenger(exchange, body);
        } else if (path.startsWith("/api/staff/")) {
            if (!staff(exchange)) {
                send(exchange, 401, map("error", "Staff sign-in is required."));
                return;
            }
            staffApi(exchange, path, query, body);
        } else {
            send(exchange, 404, map("error", "Unknown request."));
        }
    }

    static void login(HttpExchange exchange, Map<String, String> body) throws Exception {
        String username = body.get("username");
        String password = body.get("password");
        try (Connection connection = open();
                PreparedStatement statement = connection.prepareStatement(
                        "select username from login where username = ? and password = ?")) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    send(exchange, 401, map("error", "That username and password do not match."));
                    return;
                }
            }
        }
        String token = UUID.randomUUID().toString();
        STAFF.put(token, System.currentTimeMillis() + 12L * 60L * 60L * 1000L);
        Map<String, Object> response = new LinkedHashMap<String, Object>();
        response.put("ok", Boolean.TRUE);
        response.put("name", username);
        response.put("token", token);
        send(exchange, 200, response);
    }

    static void flights(HttpExchange exchange, Map<String, String> query) throws Exception {
        String from = query.get("from");
        String to = query.get("to");
        if (from == null || to == null || from.equals(to)) {
            send(exchange, 400, map("error", "Choose two different cities."));
            return;
        }
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        try (Connection connection = open();
                PreparedStatement statement = connection.prepareStatement(
                        "select f_code, f_name, src, dst from flight where src = ? and dst = ?")) {
            statement.setString(1, from);
            statement.setString(2, to);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    Map<String, Object> row = new LinkedHashMap<String, Object>();
                    row.put("code", results.getString("f_code"));
                    row.put("name", results.getString("f_name"));
                    row.put("from", results.getString("src"));
                    row.put("to", results.getString("dst"));
                    rows.add(row);
                }
            }
        }
        send(exchange, 200, map("flights", rows));
    }

    static void book(HttpExchange exchange, Map<String, String> body) throws Exception {
        String name = text(body, "name");
        String passport = text(body, "passport");
        String phone = text(body, "phone");
        String nationality = text(body, "nationality");
        String address = text(body, "address");
        String gender = "female".equalsIgnoreCase(text(body, "gender")) ? "female" : "male";
        String date = text(body, "date");
        String time = text(body, "time");
        String code = text(body, "code");
        String from = text(body, "from");
        String to = text(body, "to");
        if (name.isEmpty() || passport.isEmpty() || phone.isEmpty() || date.isEmpty() || code.isEmpty()) {
            send(exchange, 400, map("error", "Name, passport, phone, date, and a flight are required."));
            return;
        }
        if (name.length() > 30 || passport.length() > 30 || phone.length() > 30) {
            send(exchange, 400, map("error", "Name, passport, and phone must be 30 characters or fewer."));
            return;
        }
        String stamp = String.valueOf(System.currentTimeMillis());
        String pnr = "P" + stamp.substring(Math.max(0, stamp.length() - 6));
        String ticket = "T" + stamp.substring(Math.max(0, stamp.length() - 5));
        try (Connection connection = open()) {
            try (PreparedStatement passenger = connection.prepareStatement(
                    "insert into passenger values (?, ?, ?, ?, ?, ?, ?, ?)")) {
                passenger.setString(1, pnr);
                passenger.setString(2, address);
                passenger.setString(3, nationality);
                passenger.setString(4, name);
                passenger.setString(5, gender);
                passenger.setString(6, phone);
                passenger.setString(7, passport);
                passenger.setString(8, code);
                passenger.executeUpdate();
            }
            try (PreparedStatement reservation = connection.prepareStatement(
                    "insert into reservation values (?, ?, ?, ?, ?, ?, ?)")) {
                reservation.setString(1, pnr);
                reservation.setString(2, ticket);
                reservation.setString(3, code);
                reservation.setString(4, date);
                reservation.setString(5, time.isEmpty() ? "9:00 AM" : time);
                reservation.setString(6, from);
                reservation.setString(7, to);
                reservation.executeUpdate();
            }
        }
        Map<String, Object> response = new LinkedHashMap<String, Object>();
        response.put("ok", Boolean.TRUE);
        response.put("pnr", pnr);
        response.put("ticket", ticket);
        send(exchange, 200, response);
    }

    static void booking(HttpExchange exchange, Map<String, String> query) throws Exception {
        String pnr = query.get("pnr");
        if (pnr == null || pnr.trim().isEmpty()) {
            send(exchange, 400, map("error", "Enter a PNR."));
            return;
        }
        pnr = pnr.trim();
        try (Connection connection = open();
                PreparedStatement statement = connection.prepareStatement(
                        "select p.name, p.passport_no, p.ph_no, p.nationality, p.fl_code, "
                                + "r.ticket_id, r.jny_date, r.jny_time, r.src, r.dst "
                                + "from passenger p left join reservation r on p.pnr_no = r.pnr_no where p.pnr_no = ?")) {
            statement.setString(1, pnr);
            String name;
            String passport;
            String phone;
            String nationality;
            String flight;
            String ticket;
            String date;
            String time;
            String from;
            String to;
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    send(exchange, 404, map("error", "No booking found for " + pnr + "."));
                    return;
                }
                name = blank(results.getString("name"));
                passport = blank(results.getString("passport_no"));
                phone = blank(results.getString("ph_no"));
                nationality = blank(results.getString("nationality"));
                flight = blank(results.getString("fl_code"));
                ticket = blank(results.getString("ticket_id"));
                date = blank(results.getString("jny_date"));
                time = blank(results.getString("jny_time"));
                from = blank(results.getString("src"));
                to = blank(results.getString("dst"));
            }
            Map<String, Object> trip = new LinkedHashMap<String, Object>();
            trip.put("pnr", pnr);
            trip.put("name", name);
            trip.put("passport", passport);
            trip.put("phone", phone);
            trip.put("nationality", nationality);
            trip.put("flight", flight);
            trip.put("ticket", ticket);
            trip.put("date", date);
            trip.put("time", time);
            trip.put("from", from);
            trip.put("to", to);
            trip.put("payment", paymentLine(connection, pnr));
            trip.put("cancellation", cancelLine(connection, pnr));
            send(exchange, 200, map("booking", trip));
        }
    }

    static void pay(HttpExchange exchange, Map<String, String> body) throws Exception {
        String pnr = text(body, "pnr");
        String amount = text(body, "amount");
        String card = text(body, "card");
        if (pnr.isEmpty() || amount.isEmpty() || card.isEmpty()) {
            send(exchange, 400, map("error", "PNR, amount, and card number are required."));
            return;
        }
        try (Connection connection = open()) {
            String phone;
            try (PreparedStatement statement = connection.prepareStatement(
                    "select ph_no from passenger where pnr_no = ?")) {
                statement.setString(1, pnr);
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        send(exchange, 404, map("error", "No booking found for " + pnr + "."));
                        return;
                    }
                    phone = results.getString(1);
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "select paid_amt from payment where pnr_no = ?")) {
                statement.setString(1, pnr);
                try (ResultSet results = statement.executeQuery()) {
                    if (results.next()) {
                        send(exchange, 400, map("error", "PNR " + pnr + " is already paid (" + results.getString(1) + ")."));
                        return;
                    }
                }
            }
            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            try (PreparedStatement statement = connection.prepareStatement(
                    "insert into payment values (?, ?, '-', ?, ?, ?)")) {
                statement.setString(1, pnr);
                statement.setString(2, phone == null ? "" : phone);
                statement.setString(3, card);
                statement.setString(4, amount);
                statement.setString(5, today);
                statement.executeUpdate();
            }
        }
        send(exchange, 200, map("ok", Boolean.TRUE));
    }

    static void cancelPassenger(HttpExchange exchange, Map<String, String> body) throws Exception {
        String pnr = text(body, "pnr");
        if (pnr.isEmpty()) {
            send(exchange, 400, map("error", "Enter a PNR."));
            return;
        }
        try (Connection connection = open()) {
            String flight;
            try (PreparedStatement statement = connection.prepareStatement(
                    "select fl_code from passenger where pnr_no = ?")) {
                statement.setString(1, pnr);
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        send(exchange, 404, map("error", "No booking found for " + pnr + "."));
                        return;
                    }
                    flight = results.getString(1);
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "select cancellation_no from cancellation where pnr_no = ?")) {
                statement.setString(1, pnr);
                try (ResultSet results = statement.executeQuery()) {
                    if (results.next()) {
                        send(exchange, 400, map("error", "PNR " + pnr + " is already cancelled (" + results.getString(1) + ")."));
                        return;
                    }
                }
            }
            String stamp = String.valueOf(System.currentTimeMillis());
            String number = "C" + stamp.substring(Math.max(0, stamp.length() - 6));
            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            try (PreparedStatement statement = connection.prepareStatement(
                    "insert into cancellation (pnr_no, cancellation_no, cancellation_date, fli_code) values (?, ?, ?, ?)")) {
                statement.setString(1, pnr);
                statement.setString(2, number);
                statement.setString(3, today);
                statement.setString(4, flight);
                statement.executeUpdate();
            }
            send(exchange, 200, map("ok", Boolean.TRUE, "reference", number));
        }
    }

    static void staffApi(HttpExchange exchange, String path, Map<String, String> query, Map<String, String> body) throws Exception {
        if ("/api/staff/flight".equals(path)) {
            String code = query.get("code");
            List<Map<String, Object>> rows = query(openQuery(
                    "select f_code, f_name, src, dst, capacity, class_code, class_name from flight, sector where f_code = ? and flight_code = f_code",
                    code),
                    new String[] {"Flight", "Name", "From", "To", "Capacity", "Class code", "Class"});
            send(exchange, 200, map("rows", rows));
        } else if ("/api/staff/journeys".equals(path)) {
            List<Map<String, Object>> rows = query(openQuery(
                    "select pnr_no, ticket_id, f_code, jny_date, jny_time, src, dst from reservation where src = ? and dst = ?",
                    query.get("from"), query.get("to")),
                    new String[] {"PNR", "Ticket", "Flight", "Date", "Time", "From", "To"});
            send(exchange, 200, map("rows", rows));
        } else if ("/api/staff/payment".equals(path)) {
            List<Map<String, Object>> rows = query(openQuery(
                    "select pnr_no, paid_amt, pay_date, cheque_no, card_no, ph_no from payment where pnr_no = ?",
                    query.get("pnr")),
                    new String[] {"PNR", "Amount", "Paid on", "Cheque", "Card", "Phone"});
            send(exchange, 200, map("rows", rows));
        } else if ("/api/staff/customer".equals(path)) {
            addCustomer(exchange, body);
        } else if ("/api/staff/cancel".equals(path)) {
            staffCancel(exchange, body);
        } else {
            send(exchange, 404, map("error", "Unknown staff request."));
        }
    }

    static PreparedStatement openQuery(String sql, String... values) throws SQLException {
        Connection connection = open();
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            statement.setString(i + 1, values[i] == null ? "" : values[i]);
        }
        return statement;
    }

    static List<Map<String, Object>> query(PreparedStatement statement, String[] labels) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        try (Connection connection = statement.getConnection();
                ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                for (int i = 0; i < labels.length; i++) {
                    row.put(labels[i], blank(results.getString(i + 1)));
                }
                rows.add(row);
            }
        }
        return rows;
    }

    static void addCustomer(HttpExchange exchange, Map<String, String> body) throws Exception {
        String name = text(body, "name");
        String pnr = text(body, "pnr");
        String code = text(body, "code");
        if (name.isEmpty() || pnr.isEmpty() || code.isEmpty()) {
            send(exchange, 400, map("error", "Name, PNR, and flight code are required."));
            return;
        }
        String gender = "female".equalsIgnoreCase(text(body, "gender")) ? "female" : "male";
        try (Connection connection = open();
                PreparedStatement statement = connection.prepareStatement(
                        "insert into passenger values (?, ?, ?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, pnr);
            statement.setString(2, text(body, "address"));
            statement.setString(3, text(body, "nationality"));
            statement.setString(4, name);
            statement.setString(5, gender);
            statement.setString(6, text(body, "phone"));
            statement.setString(7, text(body, "passport"));
            statement.setString(8, code);
            statement.executeUpdate();
        }
        send(exchange, 200, map("ok", Boolean.TRUE));
    }

    static void staffCancel(HttpExchange exchange, Map<String, String> body) throws Exception {
        String pnr = text(body, "pnr");
        String number = text(body, "number");
        String date = text(body, "date");
        String flight = text(body, "code");
        if (pnr.isEmpty() || number.isEmpty() || date.isEmpty() || flight.isEmpty()) {
            send(exchange, 400, map("error", "Fill in every field."));
            return;
        }
        try (Connection connection = open();
                PreparedStatement statement = connection.prepareStatement(
                        "insert into cancellation (pnr_no, cancellation_no, cancellation_date, fli_code) values (?, ?, ?, ?)")) {
            statement.setString(1, pnr);
            statement.setString(2, number);
            statement.setString(3, date);
            statement.setString(4, flight);
            statement.executeUpdate();
        }
        send(exchange, 200, map("ok", Boolean.TRUE));
    }

    static String paymentLine(Connection connection, String pnr) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "select paid_amt, pay_date from payment where pnr_no = ?")) {
            statement.setString(1, pnr);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return "Unpaid";
                }
                return results.getString(1) + " on " + results.getString(2);
            }
        }
    }

    static String cancelLine(Connection connection, String pnr) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "select cancellation_no, cancellation_date from cancellation where pnr_no = ?")) {
            statement.setString(1, pnr);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return "Active";
                }
                return results.getString(1) + " on " + results.getString(2);
            }
        }
    }

    static void ensureRoutes() {
        String[][] routes = {
                {"f2101", "Manila Express", "Philippines", "China"},
                {"f3308", "Pacific Night", "Philippines", "Australia"},
                {"f4412", "Desert Link", "Saudi Arabia", "Philippines"},
                {"f5520", "Northern Route", "China", "Russia"},
                {"f6602", "Harbor Line", "Australia", "United States"}
        };
        try (Connection connection = open()) {
            for (String[] route : routes) {
                try (PreparedStatement exists = connection.prepareStatement("select f_code from flight where f_code = ?")) {
                    exists.setString(1, route[0]);
                    try (ResultSet results = exists.executeQuery()) {
                        if (results.next()) {
                            continue;
                        }
                    }
                }
                try (PreparedStatement insert = connection.prepareStatement("insert into flight values (?, ?, ?, ?)")) {
                    insert.setString(1, route[0]);
                    insert.setString(2, route[1]);
                    insert.setString(3, route[2]);
                    insert.setString(4, route[3]);
                    insert.executeUpdate();
                }
                try (PreparedStatement cabin = connection.prepareStatement("insert into sector values (?, ?, ?, ?)")) {
                    cabin.setString(1, route[0]);
                    cabin.setString(2, "180");
                    cabin.setString(3, "C");
                    cabin.setString(4, "ECONOMY");
                    cabin.executeUpdate();
                    cabin.setString(2, "24");
                    cabin.setString(3, "B");
                    cabin.setString(4, "BUSINESS CLASS");
                    cabin.executeUpdate();
                }
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    static boolean staff(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return false;
        }
        String token = header.substring(7).trim();
        Long expires = STAFF.get(token);
        if (expires == null || expires < System.currentTimeMillis()) {
            STAFF.remove(token);
            return false;
        }
        return true;
    }

    static void ensureSchema() throws SQLException {
        String[] statements = new String[] {
                "create table if not exists login (username varchar(30) not null, password varchar(30) not null)",
                "create table if not exists flight (f_code varchar(30) not null, f_name varchar(30) not null, src varchar(30) not null, dst varchar(30) not null)",
                "create table if not exists sector (flight_code varchar(30) not null, capacity varchar(30) not null, class_code varchar(30) not null, class_name varchar(30) not null)",
                "create table if not exists passenger (pnr_no varchar(30) not null, address text not null, nationality varchar(30) not null, name varchar(30) not null, gender varchar(30) not null, ph_no varchar(30) not null, passport_no varchar(30) not null, fl_code varchar(30) not null)",
                "create table if not exists reservation (pnr_no varchar(30) not null, ticket_id varchar(30) not null, f_code varchar(30) not null, jny_date varchar(30) not null, jny_time varchar(30) not null, src varchar(30) not null, dst varchar(30) not null)",
                "create table if not exists payment (pnr_no varchar(30) not null, ph_no varchar(30) not null, cheque_no varchar(30) not null, card_no varchar(30) not null, paid_amt varchar(30) not null, pay_date varchar(30) not null)",
                "create table if not exists cancellation (pnr_no varchar(30) not null, cancellation_no varchar(30) not null, cancellation_date varchar(30) not null, fli_code varchar(30) not null)",
                "insert into login (username, password) select 'admin', 'admin' where not exists (select 1 from login where username = 'admin')",
                "insert into flight (f_code, f_name, src, dst) select 'f1005', 'flight 1005', 'Philippines', 'United States' where not exists (select 1 from flight where f_code = 'f1005')",
                "insert into sector (flight_code, capacity, class_code, class_name) select 'f1005', '500', 'C', 'ECONOMY' where not exists (select 1 from sector where flight_code = 'f1005' and class_code = 'C')"
        };
        try (Connection connection = open()) {
            for (String statement : statements) {
                try (PreparedStatement prepared = connection.prepareStatement(statement)) {
                    prepared.executeUpdate();
                }
            }
        }
    }

    static Connection open() throws SQLException {
        if (DB.startsWith("jdbc:sqlite")) {
            return DriverManager.getConnection(DB);
        }
        return DriverManager.getConnection(DB, DB_USER, DB_PASSWORD);
    }

    static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isEmpty() ? fallback : value;
    }

    static void file(HttpExchange exchange, String path) throws IOException {
        String name = "/".equals(path) ? "index.html" : path.replaceFirst("^/", "");
        if (name.contains("..")) {
            send(exchange, 404, map("error", "Not found."));
            return;
        }
        Path file = PUBLIC.resolve(name).normalize();
        if (!file.startsWith(PUBLIC.toAbsolutePath().normalize()) && !file.startsWith(PUBLIC.normalize())) {
            send(exchange, 404, map("error", "Not found."));
            return;
        }
        if (!Files.exists(file) || Files.isDirectory(file)) {
            file = PUBLIC.resolve("index.html");
        }
        byte[] bytes = Files.readAllBytes(file);
        String type = file.toString().endsWith(".css") ? "text/css" : file.toString().endsWith(".js") ? "text/javascript" : "text/html; charset=utf-8";
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    static void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = json(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream input = exchange.getRequestBody()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static Map<String, String> query(HttpExchange exchange) {
        Map<String, String> values = new LinkedHashMap<String, String>();
        String raw = exchange.getRequestURI().getRawQuery();
        if (raw == null) {
            return values;
        }
        for (String part : raw.split("&")) {
            int cut = part.indexOf('=');
            if (cut < 0) {
                continue;
            }
            values.put(decode(part.substring(0, cut)), decode(part.substring(cut + 1)));
        }
        return values;
    }

    static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    static Map<String, String> jsonObject(String raw) {
        Map<String, String> values = new LinkedHashMap<String, String>();
        if (raw == null) {
            return values;
        }
        int index = 0;
        while (index < raw.length()) {
            int keyStart = raw.indexOf('"', index);
            if (keyStart < 0) {
                break;
            }
            int keyEnd = raw.indexOf('"', keyStart + 1);
            if (keyEnd < 0) {
                break;
            }
            String key = raw.substring(keyStart + 1, keyEnd);
            int colon = raw.indexOf(':', keyEnd);
            if (colon < 0) {
                break;
            }
            int valueStart = raw.indexOf('"', colon + 1);
            if (valueStart < 0) {
                break;
            }
            StringBuilder value = new StringBuilder();
            int cursor = valueStart + 1;
            while (cursor < raw.length()) {
                char character = raw.charAt(cursor);
                if (character == '\\' && cursor + 1 < raw.length()) {
                    value.append(raw.charAt(cursor + 1));
                    cursor += 2;
                    continue;
                }
                if (character == '"') {
                    break;
                }
                value.append(character);
                cursor++;
            }
            values.put(key, value.toString());
            index = cursor + 1;
        }
        return values;
    }

    static String json(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Boolean || value instanceof Number) {
            return value.toString();
        }
        if (value instanceof Map) {
            StringBuilder builder = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                if (!first) {
                    builder.append(',');
                }
                first = false;
                builder.append(json(String.valueOf(entry.getKey()))).append(':').append(json(entry.getValue()));
            }
            return builder.append('}').toString();
        }
        if (value instanceof List) {
            StringBuilder builder = new StringBuilder("[");
            boolean first = true;
            for (Object item : (List<?>) value) {
                if (!first) {
                    builder.append(',');
                }
                first = false;
                builder.append(json(item));
            }
            return builder.append(']').toString();
        }
        return "\"" + String.valueOf(value)
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "") + "\"";
    }

    static Map<String, Object> map(Object... pairs) {
        Map<String, Object> values = new LinkedHashMap<String, Object>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            values.put(String.valueOf(pairs[i]), pairs[i + 1]);
        }
        return values;
    }

    static String text(Map<String, String> body, String key) {
        String value = body.get(key);
        return value == null ? "" : value.trim();
    }

    static String blank(String value) {
        return value == null ? "" : value;
    }
}
