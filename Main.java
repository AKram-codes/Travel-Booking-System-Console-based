import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Random;
import java.util.InputMismatchException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;

class Color {
    static final String RESET = "\033[0m";
    static final String RED = "\033[0;31m";
    static final String GREEN = "\033[0;32m";
    static final String YELLOW = "\033[0;33m";
    static final String BLUE = "\033[0;34m";
    static final String PURPLE = "\033[0;35m";
    static final String CYAN = "\033[0;36m";
    static final String WHITE = "\033[0;37m";
    static final String RED_BOLD = "\033[1;31m";
    static final String GREEN_BOLD = "\033[1;32m";
    static final String YELLOW_BOLD = "\033[1;33m";
    static final String BLUE_BOLD = "\033[1;34m";
    static final String PURPLE_BOLD = "\033[1;35m";
    static final String CYAN_BOLD = "\033[1;36m";
    static final String WHITE_BOLD = "\033[1;37m";
    static final String BG_RED = "\033[41m";
    static final String BG_GREEN = "\033[42m";
    static final String BG_BLUE = "\033[44m";
    static final String BG_PURPLE = "\033[45m";
    static final String BG_CYAN = "\033[46m";
    static final String BLINK = "\033[5m";
    static final String DIM = "\033[2m";
    static final String BOLD = "\033[1m";

    static final String INDENT = " ".repeat(40);

    static void println(String text) {
        System.out.println(INDENT + text);
    }

    static void print(String text) {
        System.out.print(INDENT + text);
    }

    static void success(String msg) {
        println(GREEN_BOLD + msg + RESET);
    }

    static void error(String msg) {
        println(RED_BOLD + msg + RESET);
    }

    static void warn(String msg) {
        println(YELLOW_BOLD + msg + RESET);
    }

    static void info(String msg) {
        println(CYAN + msg + RESET);
    }

    static void header(String title) {
        int totalWidth = 54;
        String line = "#".repeat(totalWidth);
        System.out.println();
        println(PURPLE_BOLD + line);

        int availableSpace = totalWidth - 4; // Padding for "# " and " #"
        int padLeft = Math.max(0, (availableSpace - title.length()) / 2);
        int padRight = Math.max(0, availableSpace - title.length() - padLeft);

        println("# " + CYAN_BOLD + " ".repeat(padLeft) + title + " ".repeat(padRight) + PURPLE_BOLD + " #");
        println(line + RESET);
    }

    static void menuItem(int num, String text) {
        println(YELLOW_BOLD + "[" + num + "] " + WHITE + text + RESET);
    }

    static void divider() {
        println(DIM + "-".repeat(50) + RESET);
    }

    static void prompt(String label) {
        print(CYAN + ">> " + WHITE_BOLD + label + ": " + RESET);
    }

    static void promptPassword(String label) {
        print(CYAN + ">> " + WHITE_BOLD + label + ": " + RESET);
    }

    static void price(String label, double amount) {
        println(GREEN + "[Rs] " + label + ": " + GREEN_BOLD + "Rs." + String.format("%.2f", amount) + RESET);
    }
}

class BookingException extends Exception {
    public BookingException(String message) {
        super(message);
    }
}

interface PaymentService {
    boolean processPayment(User user, double amount) throws BookingException;

    String getPaymentMethod();
}

interface Displayable {
    void display();
}

class User {
    private final String username;
    private final String email;
    private String password;
    private final String phone;
    private final String upiPin;
    private String cardNumber;
    private String cardExpiry;
    private String cardCvv;

    public User(String username, String email, String password, String phone, String upiPin) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.upiPin = upiPin;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public String getUpiPin() {
        return upiPin;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getCardExpiry() {
        return cardExpiry;
    }

    public void setCardExpiry(String cardExpiry) {
        this.cardExpiry = cardExpiry;
    }

    public String getCardCvv() {
        return cardCvv;
    }

    public void setCardCvv(String cardCvv) {
        this.cardCvv = cardCvv;
    }

    public boolean validatePassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public boolean validateUpiPin(String inputPin) {
        return this.upiPin.equals(inputPin);
    }

    public boolean validateCardCvv(String inputCvv) {
        return this.cardCvv != null && this.cardCvv.equals(inputCvv);
    }
}

class Route implements Displayable {
    private final int id;
    private final String source;
    private final String destination;
    private final List<String> attractions;

    public Route(int id, String source, String destination, List<String> attractions) {
        this.id = id;
        this.source = source;
        this.destination = destination;
        this.attractions = attractions;
    }

    public int getId() {
        return id;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public List<String> getAttractions() {
        return Collections.unmodifiableList(attractions);
    }

    @Override
    public void display() {
        Color.println(Color.YELLOW_BOLD + "[" + id + "] " +
                Color.WHITE_BOLD + source + Color.CYAN + " ----> " +
                Color.WHITE_BOLD + destination + Color.RESET);
        Color.println(Color.DIM + "        Attractions: " +
                String.join(", ", attractions) + Color.RESET);
    }

    @Override
    public String toString() {
        return source + " -> " + destination;
    }
}

abstract class TravelMode implements Displayable {
    private final String name;
    private double pricePerSeat;
    private int seatsAvailable;

    public TravelMode(String name, double pricePerSeat, int seatsAvailable) {
        this.name = name;
        this.pricePerSeat = pricePerSeat;
        this.seatsAvailable = seatsAvailable;
    }

    public String getName() {
        return name;
    }

    public double getPricePerSeat() {
        return pricePerSeat;
    }

    public int getSeatsAvailable() {
        return seatsAvailable;
    }

    public boolean hasSeats(int count) {
        return count > 0 && count <= seatsAvailable;
    }

    public void reserveSeats(int count) throws BookingException {
        if (!hasSeats(count)) {
            throw new BookingException("Only " + seatsAvailable + " seats available. Cannot book " + count + ".");
        }
        seatsAvailable -= count;
    }

    public abstract String getModeType();

    public abstract String getModeTag();

    @Override
    public void display() {
        Color.println(Color.CYAN + "      " + getModeTag() + " " +
                Color.WHITE_BOLD + getModeType() + " -- " + name + Color.RESET);
        Color.println(Color.DIM + "        Price/seat: " + Color.GREEN +
                "Rs." + String.format("%.2f", pricePerSeat) +
                Color.DIM + "  |  Seats left: " + Color.YELLOW + seatsAvailable + Color.RESET);
    }
}

class Bus extends TravelMode {
    private final String busType;

    public Bus(String name, double pricePerSeat, int seatsAvailable, String busType) {
        super(name, pricePerSeat, seatsAvailable);
        this.busType = busType;
    }

    public String getBusType() {
        return busType;
    }

    @Override
    public String getModeType() {
        return "Bus (" + busType + ")";
    }

    @Override
    public String getModeTag() {
        return "[BUS]";
    }
}

class Flight extends TravelMode {
    private final String airlineClass;

    public Flight(String name, double pricePerSeat, int seatsAvailable, String airlineClass) {
        super(name, pricePerSeat, seatsAvailable);
        this.airlineClass = airlineClass;
    }

    public String getAirlineClass() {
        return airlineClass;
    }

    @Override
    public String getModeType() {
        return "Flight (" + airlineClass + ")";
    }

    @Override
    public String getModeTag() {
        return "[FLY]";
    }
}

class Itinerary implements Displayable {
    private final int days;
    private final List<String> dayPlans;
    private final List<String> destinations;
    private final double price;

    public Itinerary(int days, List<String> dayPlans, List<String> destinations, double price) {
        if (days < 3 || days > 7) {
            throw new IllegalArgumentException("Itinerary must be between 3 and 7 days.");
        }
        this.days = days;
        this.dayPlans = dayPlans;
        this.destinations = destinations;
        this.price = price;
    }

    public int getDays() {
        return days;
    }

    public List<String> getDayPlans() {
        return Collections.unmodifiableList(dayPlans);
    }

    public List<String> getDestinations() {
        return Collections.unmodifiableList(destinations);
    }

    public double getPrice() {
        return price;
    }

    @Override
    public void display() {
        display(null);
    }

    public void display(LocalDate startDate) {
        Color.println(Color.CYAN_BOLD + "      [" + days + "-DAY ITINERARY]" +
                Color.GREEN_BOLD + "  Rs." + String.format("%.2f", price) + Color.RESET);
        Color.println(Color.DIM + "      Destinations: " +
                Color.WHITE + String.join(" -> ", destinations) + Color.RESET);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (int i = 0; i < dayPlans.size(); i++) {
            String dayColor = (i % 2 == 0) ? Color.YELLOW : Color.CYAN;
            String dayPrefix = "        Day " + (i + 1);
            if (startDate != null) {
                dayPrefix += " (" + startDate.plusDays(i).format(dtf) + ")";
            }
            Color.println(dayColor + dayPrefix + ": " +
                    Color.WHITE + dayPlans.get(i) + Color.RESET);
        }
    }

    public String toSummary() {
        return days + "-Day (" + String.join(", ", destinations) + ")";
    }
}

class Booking implements Displayable {
    private static int counter = 1000;

    private final String bookingId;
    private final String userEmail;
    private final Route route;
    private final TravelMode travelMode;
    private final Itinerary itinerary;
    private final int seatsBooked;
    private final double totalPrice;
    private final Date bookingDate;
    private final LocalDate travelDate;

    public Booking(String userEmail, Route route, TravelMode travelMode,
            Itinerary itinerary, int seatsBooked, double totalPrice, LocalDate travelDate) {
        this.bookingId = "TBS-" + (++counter);
        this.userEmail = userEmail;
        this.route = route;
        this.travelMode = travelMode;
        this.itinerary = itinerary;
        this.seatsBooked = seatsBooked;
        this.totalPrice = totalPrice;
        this.bookingDate = new Date();
        this.travelDate = travelDate;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Route getRoute() {
        return route;
    }

    public TravelMode getTravelMode() {
        return travelMode;
    }

    public Itinerary getItinerary() {
        return itinerary;
    }

    public int getSeatsBooked() {
        return seatsBooked;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    @Override
    public void display() {
        int width = 60;
        String line = "-".repeat(width);
        Color.println(Color.PURPLE_BOLD + "+" + line + "+");
        Color.println("| " + Color.CYAN_BOLD + "Booking ID: " + Color.WHITE_BOLD + bookingId +
                " ".repeat(Math.max(0, width - 14 - bookingId.length())) + Color.PURPLE_BOLD + "|");
        Color.println("+" + line + "+" + Color.RESET);

        printRow("Route", route.toString());
        printRow("Travel Date", travelDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        printRow("Travel Mode", travelMode.getModeType());
        printRow("Operator", travelMode.getName());
        printRow("Itinerary", itinerary.toSummary());
        printRow("Seats", String.valueOf(seatsBooked));
        printRow("Total Price", "Rs." + String.format("%.2f", totalPrice));
        printRow("Booked On", bookingDate.toString().substring(0, 16));

        Color.println(Color.PURPLE_BOLD + "+" + line + "+" + Color.RESET);
    }

    private void printRow(String label, String value) {
        int width = 60;
        String prefix = " " + label + ": ";
        int prefixLen = prefix.length();
        int valueLimit = width - prefixLen - 1;

        List<String> valueLines = new ArrayList<>();
        if (value.length() <= valueLimit) {
            valueLines.add(value);
        } else {
            int start = 0;
            while (start < value.length()) {
                int end = Math.min(start + valueLimit, value.length());
                valueLines.add(value.substring(start, end));
                start = end;
            }
        }

        for (int i = 0; i < valueLines.size(); i++) {
            String currentPrefix = (i == 0) ? prefix : " ".repeat(prefixLen);
            String currentValue = valueLines.get(i);
            int padding = width - currentPrefix.length() - currentValue.length();
            Color.println(Color.PURPLE_BOLD + "|" + Color.WHITE + currentPrefix + currentValue +
                    " ".repeat(Math.max(0, padding)) + Color.PURPLE_BOLD + "|" + Color.RESET);
        }
    }
}

class AuthService {
    private final Map<String, User> userStore = new HashMap<>();

    public AuthService() {
        // demo details
        User demo = new User("Demo User", "demo.user@gmail.com", "Demo@123", "9876543210", "1234");
        userStore.put(demo.getEmail().toLowerCase(), demo);
    }

    public boolean isValidUsername(String username) {
        if (username == null || username.isBlank()) {
            Color.error("Username cannot be empty.");
            return false;
        }
        if (!Character.isLetter(username.charAt(0))) {
            Color.error("Username must start with a letter.");
            return false;
        }
        return true;
    }

    public boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) {
            Color.error("Email cannot be empty.");
            return false;
        }

        String emailLower = email.toLowerCase();

        // Rule: Start with letter or digit
        if (!Character.isLetterOrDigit(emailLower.charAt(0))) {
            Color.error("Email must start with a letter or digit.");
            return false;
        }

        // Rule: No period at first or last
        if (emailLower.startsWith(".") || emailLower.endsWith(".")) {
            Color.error("Email cannot start or end with a period.");
            return false;
        }

        // Rule: Allowed characters a-z, 0-9, ., _, and @ (standard for email)
        boolean hasBaseChar = false;
        for (char c : emailLower.toCharArray()) {
            if (Character.isLetterOrDigit(c))
                hasBaseChar = true;
            if (!(Character.isLowerCase(c) || Character.isDigit(c) || c == '.' || c == '@')) {
                Color.error("Email contains invalid characters. Only lower letters, digits,and '.' are allowed.");
                return false;
            }
        }

        if (!hasBaseChar) {
            Color.error("Email must contain at least one letter or digit.");
            return false;
        }

        // Gmail format check integration
        if (!emailLower.endsWith("@gmail.com")) {
            Color.error("Email must be a valid Gmail address (ending with @gmail.com).");
            return false;
        }

        // Length before @gmail.com must be >= 2
        int atIndex = emailLower.indexOf('@');
        if (atIndex < 2) {
            Color.error("Email must have at least 2 characters before '@gmail.com'.");
            return false;
        }

        return true;
    }

    public boolean isEmailUnique(String email) {
        if (userStore.containsKey(email.toLowerCase())) {
            // Logic handled interactively in doRegister
            return false;
        }
        return true;
    }

    public boolean isPhoneUnique(String phone) {
        for (User u : userStore.values()) {
            if (u.getPhone().equals(phone)) {
                Color.error("An account with this phone number already exists.");
                return false;
            }
        }
        return true;
    }

    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            Color.error("Password must be at least 8 characters.");
            return false;
        }
        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c))
                hasUpper = true;
            else if (Character.isLowerCase(c))
                hasLower = true;
            else if (Character.isDigit(c))
                hasDigit = true;
            else if (!Character.isLetterOrDigit(c))
                hasSpecial = true;
        }
        /*
         * if (!(hasUpper && hasLower && hasDigit && hasSpecial)) {
         * Color.
         * error("Password must have at least 1 uppercase, 1 lowercase, 1 digit, and 1 special character."
         * );
         * return false;
         * }
         */
        if (!hasUpper && !hasLower && !hasDigit && !hasSpecial) {
            Color.error("Password must have at least 1 uppercase, 1 lowercase, 1 digit, and 1 special character.");
            return false;
        }
        if (!hasUpper && !hasLower && !hasDigit) {
            Color.error("Password must have at least 1 uppercase, 1 lowercase, 1 digit.");
            return false;
        }
        if (!hasUpper && !hasLower && !hasSpecial) {
            Color.error("Password must have at least 1 uppercase, 1 lowercase, 1 special character.");
            return false;
        }
        if (!hasUpper && !hasDigit && !hasSpecial) {
            Color.error("Password must have at least 1 uppercase, 1 digit, 1 special character.");
            return false;
        }
        if (!hasLower && !hasDigit && !hasSpecial) {
            Color.error("Password must have at least 1 lowercase, 1 digit, 1 special character.");
            return false;
        }
        if (!hasUpper && !hasLower) {
            Color.error("Password must have at least 1 uppercase, 1 lowercase.");
            return false;
        }
        if (!hasUpper && !hasDigit) {
            Color.error("Password must have at least 1 uppercase, 1 digit.");
            return false;
        }
        if (!hasUpper && !hasSpecial) {
            Color.error("Password must have at least 1 uppercase, 1 special character.");
            return false;
        }
        if (!hasLower && !hasDigit) {
            Color.error("Password must have at least 1 lowercase, 1 digit.");
            return false;
        }
        if (!hasLower && !hasSpecial) {
            Color.error("Password must have at least 1 lowercase, 1 special character.");
            return false;
        }
        if (!hasDigit && !hasSpecial) {
            Color.error("Password must have at least 1 digit, 1 special character.");
            return false;
        }
        if (!(hasUpper)) {
            Color.error("Password must have at least 1 uppercase character.");
            return false;
        }
        if (!(hasLower)) {
            Color.error("Password must have at least 1 lowercase character.");
            return false;
        }
        if (!(hasDigit)) {
            Color.error("Password must have at least 1 digit.");
            return false;
        }
        if (!(hasSpecial)) {
            Color.error("Password must have at least 1 special character.");
            return false;
        }

        return true;
    }

    public boolean isValidPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            Color.error("Phone number cannot be empty");
            return false;
        }

        phone = phone.trim();

        // Remove +91
        if (phone.startsWith("+91")) {
            phone = phone.substring(3);
        }
        // Remove 91 (without +)
        else if (phone.startsWith("91") && phone.length() == 12) {
            phone = phone.substring(2);
        }
        // Remove leading 0
        else if (phone.startsWith("0") && phone.length() == 11) {
            phone = phone.substring(1);
        }
        if (phone.length() != 10 || !phone.matches("\\d{10}")) {
            Color.error("Phone number must be exactly 10 digits");
            return false;
        }
        char firstChar = phone.charAt(0);
        if (firstChar < '6' || firstChar > '9') {
            Color.error("Phone number must start with a digit between 6 and 9");
            return false;
        }
        return true;
    }

    public boolean isSecureInput(String input) {
        if (input == null || input.isEmpty())
            return false;

        // Check for all same digits
        boolean allSame = true;
        for (int i = 1; i < input.length(); i++) {
            if (input.charAt(i) != input.charAt(0)) {
                allSame = false;
                break;
            }
        }
        if (allSame) {
            Color.error("Input cannot consist of all the same digits (e.g., 111).");
            return false;
        }

        // Check for sequential digits
        boolean sequentialForward = true;
        boolean sequentialBackward = true;
        for (int i = 1; i < input.length(); i++) {
            if (input.charAt(i) != input.charAt(i - 1) + 1)
                sequentialForward = false;
            if (input.charAt(i) != input.charAt(i - 1) - 1)
                sequentialBackward = false;
        }
        if (sequentialForward || sequentialBackward) {
            Color.error("Input cannot consist of sequential digits (e.g., 123 or 321).");
            return false;
        }

        return true;
    }

    public boolean isValidUpiPin(String upiPin) {
        if (upiPin == null || upiPin.length() != 4 || !upiPin.matches("\\d{4}")) {
            Color.error("UPI PIN must be exactly 4 digits.");
            return false;
        }
        return isSecureInput(upiPin);
    }

    public boolean isValidCard(String card) {
        if (card == null || card.length() != 16 || !card.matches("\\d{16}")) {
            Color.error("Card number must be exactly 16 digits.");
            return false;
        }

        // Constraint: No all same digits
        boolean allSame = true;
        for (int i = 1; i < card.length(); i++) {
            if (card.charAt(i) != card.charAt(0)) {
                allSame = false;
                break;
            }
        }
        if (allSame) {
            Color.error("Card number cannot consist of all same digits.");
            return false;
        }

        // Constraint: No same digits > 4 in sequence
        int repeatCount = 1;
        for (int i = 1; i < card.length(); i++) {
            if (card.charAt(i) == card.charAt(i - 1)) {
                repeatCount++;
                if (repeatCount > 4) {
                    Color.error("Card number cannot have more than 4 identical digits in a row (e.g. 11111).");
                    return false;
                }
            } else {
                repeatCount = 1;
            }
        }

        // Constraint: Series not greater than 4 digits
        int seqCount = 1;
        int lastDiff = 0;
        for (int i = 1; i < card.length(); i++) {
            int diff = card.charAt(i) - card.charAt(i - 1);
            if (Math.abs(diff) == 1 && (diff == lastDiff || seqCount == 1)) {
                seqCount++;
                lastDiff = diff;
                if (seqCount > 4) {
                    Color.error("Card number cannot have a sequence of more than 4 consecutive digits (e.g. 12345).");
                    return false;
                }
            } else {
                seqCount = 1;
                lastDiff = 0;
            }
        }

        return true;
    }

    public boolean isValidCvv(String cvv) {
        if (cvv == null || cvv.length() != 3 || !cvv.matches("\\d{3}")) {
            Color.error("CVV must be exactly 3 digits.");
            return false;
        }
        return isSecureInput(cvv);
    }

    public boolean isValidExpiry(String expiry) {
        if (expiry == null || !expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            Color.error("Invalid expiry format. Use MM/YY (e.g., 12/28).");
            return false;
        }

        // Mocked check against April 2026
        int month = Integer.parseInt(expiry.substring(0, 2));
        int year = Integer.parseInt(expiry.substring(3)) + 2000;

        if (year < 2026 || (year == 2026 && month < 4)) {
            Color.error("This card has already expired.");
            return false;
        }
        return true;
    }

    public boolean register(String username, String email, String password, String phone, String upiPin) {
        if (!isValidUsername(username) || !isValidEmail(email) || !isEmailUnique(email) ||
                !isValidPassword(password) || !isValidPhone(phone) || !isPhoneUnique(phone) || !isValidUpiPin(upiPin)) {
            return false;
        }
        User newUser = new User(username, email.toLowerCase(), password, phone, upiPin);
        userStore.put(email.toLowerCase(), newUser);
        Color.success("Registration successful! Welcome aboard, " + username + "!");
        return true;
    }

    public User login(String email, String password) {
        if (email == null || password == null) {
            Color.error("Email and password are required.");
            return null;
        }
        User user = userStore.get(email.toLowerCase());
        if (user == null) {
            Color.error("No account found with email: " + email);
            return null;
        }
        if (!user.validatePassword(password)) {
            Color.error("Incorrect password. Please try again.");
            return null;
        }
        Color.success("Welcome back, " + user.getUsername() + "!");
        return user;
    }

    public void resetPassword(String email, String newPassword) {
        User user = userStore.get(email.toLowerCase());
        if (user != null) {
            user.setPassword(newPassword);
        }
    }

    public User getUserByEmail(String email) {
        return userStore.get(email.toLowerCase());
    }
}

class UPIPayment implements PaymentService {

    @Override
    public boolean processPayment(User user, double amount) throws BookingException {
        // Business logic moved to TravelApp interaction loop
        return true;
    }

    @Override
    public String getPaymentMethod() {
        return "UPI";
    }
}

class CardPayment implements PaymentService {

    @Override
    public boolean processPayment(User user, double amount) throws BookingException {
        // Interaction logic moved to TravelApp
        return true;
    }

    @Override
    public String getPaymentMethod() {
        return "Credit/Debit Card";
    }
}

class BookingService {
    private final List<Booking> bookings = new ArrayList<>();

    public Booking createBooking(String userEmail, Route route, TravelMode mode,
            Itinerary itinerary, int seats, LocalDate travelDate) throws BookingException {
        if (seats <= 0) {
            throw new BookingException("Number of seats must be at least 1.");
        }
        if (!mode.hasSeats(seats)) {
            throw new BookingException("Only " + mode.getSeatsAvailable() + " seats available on " +
                    mode.getName() + ". Cannot book " + seats + ".");
        }

        double totalPrice = seats * (itinerary.getPrice() + mode.getPricePerSeat());
        return new Booking(userEmail, route, mode, itinerary, seats, totalPrice, travelDate);
    }

    public void confirmBooking(Booking booking, TravelMode mode) throws BookingException {
        mode.reserveSeats(booking.getSeatsBooked());
        bookings.add(booking);
        Color.success("Booking " + booking.getBookingId() + " confirmed!");
    }

    public List<Booking> getUserBookings(String userEmail) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getUserEmail().equalsIgnoreCase(userEmail)) {
                result.add(b);
            }
        }
        return result;
    }
}

class ItineraryGenerator {

    private static final Map<Integer, List<List<String>>> ROUTE_ATTRACTIONS = new HashMap<>();
    private static final Map<Integer, List<List<String>>> ROUTE_DAY_ACTIVITIES = new HashMap<>();

    static {
        ROUTE_ATTRACTIONS.put(1, Arrays.asList(
                Arrays.asList("Baga Beach", "Fort Aguada", "Calangute"),
                Arrays.asList("Baga Beach", "Fort Aguada", "Dudhsagar Falls", "Anjuna"),
                Arrays.asList("Baga Beach", "Fort Aguada", "Dudhsagar Falls", "Anjuna", "Old Goa Churches"),
                Arrays.asList("Baga Beach", "Fort Aguada", "Dudhsagar Falls", "Anjuna", "Old Goa Churches",
                        "Palolem Beach"),
                Arrays.asList("Baga Beach", "Fort Aguada", "Dudhsagar Falls", "Anjuna", "Old Goa Churches",
                        "Palolem Beach", "Spice Plantation")));
        ROUTE_DAY_ACTIVITIES.put(1, Arrays.asList(
                Arrays.asList("Arrive in Goa, check-in & relax at Baga Beach",
                        "Visit Fort Aguada & water sports at Calangute", "Shopping at flea market & departure"),
                Arrays.asList("Arrive in Goa, sunset at Baga Beach", "Fort Aguada tour & Calangute parasailing",
                        "Day trip to Dudhsagar Falls", "Anjuna flea market, souvenir shopping & departure"),
                Arrays.asList("Arrive in Goa, beach walk at Baga", "Fort Aguada sightseeing & jet-ski",
                        "Dudhsagar Falls trek & picnic lunch", "Explore Anjuna & nightlife at Tito's Lane",
                        "Old Goa Churches heritage walk & departure"),
                Arrays.asList("Arrive in Goa, relax at Baga Beach", "Fort Aguada & dolphin cruise",
                        "Dudhsagar Falls full-day excursion", "Anjuna market & beach hopping",
                        "Old Goa Churches & museum visit", "Palolem Beach relaxation & departure"),
                Arrays.asList("Arrive in Goa, welcome dinner at Baga", "Fort Aguada sunrise & water sports",
                        "Dudhsagar Falls adventure trek", "Anjuna flea market & local cuisine tour",
                        "Old Goa heritage trail & Se Cathedral", "Palolem Beach & kayaking",
                        "Spice plantation tour & departure")));

        ROUTE_ATTRACTIONS.put(2, Arrays.asList(
                Arrays.asList("Solang Valley", "Hadimba Temple", "Mall Road"),
                Arrays.asList("Solang Valley", "Hadimba Temple", "Mall Road", "Rohtang Pass"),
                Arrays.asList("Solang Valley", "Hadimba Temple", "Mall Road", "Rohtang Pass", "Old Manali"),
                Arrays.asList("Solang Valley", "Hadimba Temple", "Mall Road", "Rohtang Pass", "Old Manali",
                        "Beas River"),
                Arrays.asList("Solang Valley", "Hadimba Temple", "Mall Road", "Rohtang Pass", "Old Manali",
                        "Beas River", "Naggar Castle")));
        ROUTE_DAY_ACTIVITIES.put(2, Arrays.asList(
                Arrays.asList("Arrive in Manali, explore Mall Road", "Solang Valley adventure -- paragliding & zorbing",
                        "Hadimba Temple visit & departure"),
                Arrays.asList("Arrive in Manali, Mall Road evening walk", "Solang Valley snow activities",
                        "Rohtang Pass day excursion", "Hadimba Temple, local market & departure"),
                Arrays.asList("Arrive in Manali, hot springs visit", "Solang Valley full-day adventure",
                        "Rohtang Pass & Atal Tunnel drive", "Old Manali cafes & Manu Temple",
                        "Hadimba Temple, Mall Road shopping & departure"),
                Arrays.asList("Arrive in Manali, riverside bonfire", "Solang Valley -- skiing & cable car",
                        "Rohtang Pass snowfall experience", "Old Manali exploration & live music",
                        "Beas River rafting adventure", "Hadimba Temple morning prayer & departure"),
                Arrays.asList("Arrive in Manali, explore Vashisht", "Solang Valley -- paragliding & zip-line",
                        "Rohtang Pass photography tour", "Old Manali hippie trail & cafes",
                        "Beas River rafting & nature walk", "Naggar Castle & Roerich Art Gallery",
                        "Mall Road farewell shopping & departure")));

        ROUTE_ATTRACTIONS.put(3, Arrays.asList(
                Arrays.asList("Alleppey Backwaters", "Munnar Tea Gardens", "Fort Kochi"),
                Arrays.asList("Alleppey Backwaters", "Munnar Tea Gardens", "Fort Kochi", "Thekkady Wildlife"),
                Arrays.asList("Alleppey Backwaters", "Munnar Tea Gardens", "Fort Kochi", "Thekkady Wildlife",
                        "Kovalam Beach"),
                Arrays.asList("Alleppey Backwaters", "Munnar Tea Gardens", "Fort Kochi", "Thekkady Wildlife",
                        "Kovalam Beach", "Wayanad"),
                Arrays.asList("Alleppey Backwaters", "Munnar Tea Gardens", "Fort Kochi", "Thekkady Wildlife",
                        "Kovalam Beach", "Wayanad", "Athirappilly Falls")));
        ROUTE_DAY_ACTIVITIES.put(3, Arrays.asList(
                Arrays.asList("Arrive in Kochi, explore Fort Kochi & Chinese fishing nets",
                        "Alleppey houseboat cruise through backwaters", "Munnar tea garden tour & departure"),
                Arrays.asList("Arrive in Kochi, St. Francis Church & Jew Town",
                        "Alleppey houseboat -- overnight on backwaters",
                        "Munnar -- Eravikulam National Park & tea estates",
                        "Fort Kochi sunset & Kathakali show, departure"),
                Arrays.asList("Arrive in Kochi, heritage walk", "Alleppey -- full day houseboat experience",
                        "Munnar -- tea gardens & Top Station viewpoint",
                        "Thekkady -- Periyar Wildlife Sanctuary boat ride", "Kovalam Beach relaxation & departure"),
                Arrays.asList("Arrive in Kochi, spice market visit", "Alleppey houseboat & village tour",
                        "Munnar -- Mattupetty Dam & Echo Point", "Thekkady -- elephant ride & spice plantation",
                        "Kovalam Beach -- lighthouse & swimming", "Wayanad -- Edakkal Caves & departure"),
                Arrays.asList("Arrive in Kochi, Fort Kochi walking tour",
                        "Alleppey -- houseboat & toddy shop experience", "Munnar -- tea museum & flower garden",
                        "Thekkady -- tribal village & bamboo rafting", "Kovalam -- Ayurvedic spa & beach sunset",
                        "Wayanad -- Banasura Dam & zipline", "Athirappilly Falls visit & departure")));

        ROUTE_ATTRACTIONS.put(4, Arrays.asList(
                Arrays.asList("Radhanagar Beach", "Cellular Jail", "Ross Island"),
                Arrays.asList("Radhanagar Beach", "Cellular Jail", "Ross Island", "Elephant Beach"),
                Arrays.asList("Radhanagar Beach", "Cellular Jail", "Ross Island", "Elephant Beach", "Neil Island"),
                Arrays.asList("Radhanagar Beach", "Cellular Jail", "Ross Island", "Elephant Beach", "Neil Island",
                        "Baratang Island"),
                Arrays.asList("Radhanagar Beach", "Cellular Jail", "Ross Island", "Elephant Beach", "Neil Island",
                        "Baratang Island", "North Bay")));
        ROUTE_DAY_ACTIVITIES.put(4, Arrays.asList(
                Arrays.asList("Arrive in Port Blair, Cellular Jail light & sound show",
                        "Ferry to Havelock -- Radhanagar Beach sunset", "Ross Island history tour & departure"),
                Arrays.asList("Arrive in Port Blair, Cellular Jail & Anthropological Museum",
                        "Ferry to Havelock -- Radhanagar Beach", "Elephant Beach snorkeling & glass-bottom boat",
                        "Ross Island, North Bay coral viewing & departure"),
                Arrays.asList("Arrive in Port Blair, Cellular Jail visit",
                        "Havelock Island -- Radhanagar Beach relaxation", "Elephant Beach -- scuba diving intro",
                        "Neil Island -- Bharatpur & Laxmanpur beaches", "Ross Island exploration & departure"),
                Arrays.asList("Arrive in Port Blair, Corbyn's Cove Beach", "Cellular Jail, Samudrika Museum",
                        "Havelock -- Radhanagar & kayaking", "Elephant Beach -- underwater sea walk",
                        "Neil Island -- natural rock bridge & snorkeling", "Baratang -- limestone caves & departure"),
                Arrays.asList("Arrive in Port Blair, sunset at Corbyn's Cove", "Cellular Jail & heritage walk",
                        "Havelock -- Radhanagar Beach & mangrove kayak", "Elephant Beach -- scuba diving",
                        "Neil Island -- cycling tour & stargazing", "Baratang -- mud volcano & limestone caves",
                        "North Bay -- coral safari & departure")));

        ROUTE_ATTRACTIONS.put(5, Arrays.asList(
                Arrays.asList("Amber Fort", "Hawa Mahal", "City Palace Jaipur"),
                Arrays.asList("Amber Fort", "Hawa Mahal", "City Palace Jaipur", "Mehrangarh Fort Jodhpur"),
                Arrays.asList("Amber Fort", "Hawa Mahal", "Mehrangarh Fort", "Sam Sand Dunes", "Lake Pichola Udaipur"),
                Arrays.asList("Amber Fort", "Hawa Mahal", "Mehrangarh Fort", "Sam Sand Dunes", "Lake Pichola",
                        "Pushkar Lake"),
                Arrays.asList("Amber Fort", "Hawa Mahal", "Mehrangarh Fort", "Sam Sand Dunes", "Lake Pichola",
                        "Pushkar Lake", "Ranthambore Fort")));
        ROUTE_DAY_ACTIVITIES.put(5, Arrays.asList(
                Arrays.asList("Arrive in Jaipur, Hawa Mahal & Jantar Mantar",
                        "Amber Fort elephant ride & City Palace tour", "Nahargarh Fort sunset & departure"),
                Arrays.asList("Arrive in Jaipur, Hawa Mahal evening walk", "Amber Fort, Jal Mahal & City Palace",
                        "Drive to Jodhpur -- Mehrangarh Fort & blue city walk", "Jodhpur bazaar shopping & departure"),
                Arrays.asList("Arrive in Jaipur, Hawa Mahal & local bazaar", "Amber Fort & Jaigarh Fort exploration",
                        "Drive to Jaisalmer -- Sam Sand Dunes camel safari", "Mehrangarh Fort & Jodhpur heritage",
                        "Udaipur -- Lake Pichola boat ride & departure"),
                Arrays.asList("Arrive in Jaipur, City Palace & Albert Hall Museum", "Amber Fort & Nahargarh sunset",
                        "Pushkar -- Brahma Temple & Pushkar Lake", "Jaisalmer -- Sam Sand Dunes desert camp overnight",
                        "Jodhpur -- Mehrangarh Fort & spice market",
                        "Udaipur -- Lake Pichola, Saheliyon-ki-Bari & departure"),
                Arrays.asList("Arrive in Jaipur, heritage walk & Hawa Mahal",
                        "Amber Fort, Jal Mahal & elephant village", "Pushkar -- sacred lake & rose garden visit",
                        "Jaisalmer -- golden fort & desert camping", "Jodhpur -- Mehrangarh Fort & zip-line experience",
                        "Udaipur -- City Palace, Jagdish Temple & lake cruise",
                        "Ranthambore -- wildlife safari & departure")));

    }

    public static List<Itinerary> generate(Route route) {
        List<Itinerary> itineraries = new ArrayList<>();
        int routeId = route.getId();

        List<List<String>> attractionSets = ROUTE_ATTRACTIONS.getOrDefault(routeId, getDefaultAttractions());
        List<List<String>> activitySets = ROUTE_DAY_ACTIVITIES.getOrDefault(routeId, getDefaultActivities());

        double[] prices = { 2500.0, 3500.0, 5000.0, 6500.0, 8500.0 };

        for (int i = 0; i < 5; i++) {
            int days = 3 + i;
            itineraries.add(new Itinerary(
                    days,
                    activitySets.get(i),
                    attractionSets.get(i),
                    prices[i]));
        }
        return itineraries;
    }

    private static List<List<String>> getDefaultAttractions() {
        return Arrays.asList(
                Arrays.asList("Local Market", "City Center", "Main Temple"),
                Arrays.asList("Local Market", "City Center", "Main Temple", "Lake View"),
                Arrays.asList("Local Market", "City Center", "Main Temple", "Lake View", "Hill Point"),
                Arrays.asList("Local Market", "City Center", "Main Temple", "Lake View", "Hill Point", "Museum"),
                Arrays.asList("Local Market", "City Center", "Main Temple", "Lake View", "Hill Point", "Museum",
                        "Botanical Garden"));
    }

    private static List<List<String>> getDefaultActivities() {
        return Arrays.asList(
                Arrays.asList("Arrive & explore local market", "City tour & temple visit", "Shopping & departure"),
                Arrays.asList("Arrive & check-in", "City tour & temple visit", "Lake view & nature walk",
                        "Shopping & departure"),
                Arrays.asList("Arrive & check-in", "City center exploration", "Temple & museum visit",
                        "Lake & hill excursion", "Shopping & departure"),
                Arrays.asList("Arrive & check-in", "Local market walk", "City tour & temple", "Lake boat ride",
                        "Hill station trek", "Museum visit & departure"),
                Arrays.asList("Arrive & relaxation", "Local market exploration", "City center & temple",
                        "Lake & boating", "Hill point sunrise", "Museum & botanical garden", "Shopping & departure"));
    }
}

class DataStore {
    static final List<Route> ROUTES = new ArrayList<>();
    static final Map<Integer, List<TravelMode>> TRAVEL_MODES = new HashMap<>();

    static {
        ROUTES.add(new Route(1, "Delhi", "Goa",
                Arrays.asList("Baga Beach", "Fort Aguada", "Dudhsagar Falls")));
        ROUTES.add(new Route(2, "Mumbai", "Manali",
                Arrays.asList("Solang Valley", "Rohtang Pass", "Hadimba Temple")));
        ROUTES.add(new Route(3, "Bangalore", "Kerala",
                Arrays.asList("Alleppey Backwaters", "Munnar", "Fort Kochi")));
        ROUTES.add(new Route(4, "Chennai", "Andaman",
                Arrays.asList("Radhanagar Beach", "Cellular Jail", "Ross Island")));
        ROUTES.add(new Route(5, "Hyderabad", "Rajasthan",
                Arrays.asList("Amber Fort", "Sam Sand Dunes", "Lake Pichola")));

        TRAVEL_MODES.put(1, Arrays.asList(
                new Flight("Air India Express", 4500.0, 120, "Economy"),
                new Flight("IndiGo Airlines", 5200.0, 80, "Business"),
                new Bus("RedBus Volvo", 1800.0, 40, "AC Sleeper"),
                new Bus("RSRTC Deluxe", 1200.0, 50, "Non-AC")));

        TRAVEL_MODES.put(2, Arrays.asList(
                new Flight("SpiceJet", 5800.0, 100, "Economy"),
                new Flight("Vistara", 8500.0, 60, "Business"),
                new Bus("HRTC Volvo", 2200.0, 36, "AC Sleeper"),
                new Bus("Private Travels", 1500.0, 44, "Semi-Sleeper")));

        TRAVEL_MODES.put(3, Arrays.asList(
                new Flight("IndiGo", 3200.0, 150, "Economy"),
                new Flight("Air India", 6000.0, 50, "Business"),
                new Bus("KSRTC Airavat", 1400.0, 48, "AC Sleeper"),
                new Bus("Orange Travels", 900.0, 52, "Non-AC")));

        TRAVEL_MODES.put(4, Arrays.asList(
                new Flight("GoAir", 5500.0, 90, "Economy"),
                new Flight("Air India", 9200.0, 40, "Business")));

        TRAVEL_MODES.put(5, Arrays.asList(
                new Flight("IndiGo", 4800.0, 110, "Economy"),
                new Flight("Vistara Premium", 7800.0, 55, "Business"),
                new Bus("SRS Travels", 2000.0, 38, "AC Sleeper"),
                new Bus("National Travels", 1300.0, 46, "Non-AC")));
    }

    static Route getRouteById(int id) {
        for (Route r : ROUTES) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    static List<TravelMode> getModesForRoute(int routeId) {
        return TRAVEL_MODES.getOrDefault(routeId, Collections.emptyList());
    }
}

class TravelApp {
    private final Scanner scanner = new Scanner(System.in);
    private final AuthService authService = new AuthService();
    private final BookingService bookingService = new BookingService();
    private final PaymentService paymentService = new UPIPayment();
    private User currentUser = null;

    public void run() {
        while (true) {
            try {
                if (currentUser == null) {
                    showAuthMenu();
                } else {
                    showMainMenu();
                }
            } catch (BookingException e) {
                Color.error(e.getMessage());
            } catch (InputMismatchException e) {
                Color.error("Invalid input -- please enter a valid number.");
                scanner.nextLine();
            } catch (Exception e) {
                Color.error("Something went wrong: " + e.getMessage());
                scanner.nextLine();
            }
        }
    }

    private void showAuthMenu() {
        Color.header("WELCOME -- TRAVEL BOOKING SYSTEM");
        Color.menuItem(1, "Login");
        Color.menuItem(2, "Register");
        Color.menuItem(3, "Exit");
        System.out.println();
        Color.prompt("Choose option");
        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1 -> doLogin();
            case 2 -> doRegister();
            case 3 -> {
                System.out.println();
                Color.info("Thank you for visiting! Safe travels!");
                System.out.println();
                System.exit(0);
            }
            default -> Color.warn("Invalid choice. Enter 1, 2, or 3.");
        }
    }

    private void doRegister() {
        Color.header("NEW USER REGISTRATION");
        String username;
        while (true) {
            Color.prompt("Username (must start with a letter)");
            username = scanner.nextLine().trim();
            if (authService.isValidUsername(username))
                break;
        }

        String email;
        while (true) {
            Color.prompt("Email");
            email = scanner.nextLine().trim().toLowerCase();
            if (!authService.isValidEmail(email))
                continue;
            if (!authService.isEmailUnique(email)) {
                Color.warn("Email already exists. Do you want to login? (y/n)");
                Color.prompt("Enter choice");
                String choice = scanner.nextLine().trim().toLowerCase();
                if (choice.equals("y")) {
                    doLogin();
                    return;
                } else {
                    continue;
                }
            }
            break;
        }

        String pass;
        while (true) {
            Color.prompt("Password");
            pass = scanner.nextLine().trim();
            if (authService.isValidPassword(pass))
                break;
        }

        while (true) {
            Color.promptPassword("Confirm Password");
            String confirmPass = scanner.nextLine().trim();
            if (pass.equals(confirmPass)) {
                break;
            } else {
                Color.error("Passwords do not match. Please try again.");
            }
        }

        String phone;
        while (true) {
            Color.prompt("Phone (10 digits starting with 6-9)");
            phone = scanner.nextLine().trim();
            if (authService.isValidPhone(phone) && authService.isPhoneUnique(phone))
                break;
        }

        String pin;
        while (true) {
            Color.prompt("Set 4-digit UPI PIN");
            pin = scanner.nextLine().trim();
            if (authService.isValidUpiPin(pin))
                break;
        }

        if (authService.register(username, email, pass, phone, pin)) {
            User registeredUser = authService.getUserByEmail(email);
            System.out.println();
            while (true) {
                Color.prompt("Would you like to add Card details now for faster payments? (y/n)");
                String choice = scanner.nextLine().trim().toLowerCase();
                if (choice.equals("y")) {
                    String card;
                    while (true) {
                        Color.prompt("Enter 16-digit Card Number");
                        card = scanner.nextLine().trim();
                        if (authService.isValidCard(card))
                            break;
                    }

                    String expiry;
                    while (true) {
                        Color.prompt("Enter Valid Thru (MM/YY)");
                        expiry = scanner.nextLine().trim();
                        if (authService.isValidExpiry(expiry))
                            break;
                    }

                    String cvv;
                    while (true) {
                        Color.prompt("Enter 3-digit CVV");
                        cvv = scanner.nextLine().trim();
                        if (authService.isValidCvv(cvv))
                            break;
                    }

                    registeredUser.setCardNumber(card);
                    registeredUser.setCardExpiry(expiry);
                    registeredUser.setCardCvv(cvv);
                    Color.success("Card details linked successfully!");
                    break;
                } else if (choice.equals("n")) {
                    break;
                } else {
                    Color.warn("Invalid choice. Please enter 'y' or 'n'.");
                }
            }
            currentUser = null;
        }
    }

    private void doLogin() {
        Color.header("USER LOGIN");
        int maxAttempts = 3;
        int totalAttempts = 0;
        while (totalAttempts < maxAttempts) {
            Color.prompt("Email");
            String email = scanner.nextLine().trim().toLowerCase();
            totalAttempts++;

            User user = authService.getUserByEmail(email);
            if (user == null) {
                Color.error("No account found with email: " + email);
                continue;
            }

            // User found, attempt password entry
            while (totalAttempts < maxAttempts) {
                Color.promptPassword("Password");
                String pass = scanner.nextLine().trim();
                totalAttempts++;

                if (user.validatePassword(pass)) {
                    currentUser = user;
                    Color.success("Welcome back, " + user.getUsername() + "!");
                    return;
                } else {
                    Color.error("Incorrect password.");
                }
            }
        }

        // Lockout mechanism
        Color.warn("Maximum login attempts exceeded.");
        while (true) {
            Color.menuItem(1, "Forgot Password (type 'fp')");
            Color.menuItem(2, "Back (type 'b')");
            Color.prompt("Select action");
            String choice = scanner.nextLine().trim().toLowerCase();
            if (choice.equals("fp") || choice.equals("1")) {
                doForgotPassword();
                return;
            } else if (choice.equals("b") || choice.equals("2")) {
                return;
            } else {
                Color.error("Only 'fp' or 'b' or '1' or '2' are allowed.");
            }
        }
    }

    private void doForgotPassword() {
        Color.header("FORGOT PASSWORD RECOVERY");
        Color.prompt("Enter your registered email");
        String email = scanner.nextLine().trim().toLowerCase();
        User user = authService.getUserByEmail(email);

        if (user == null) {
            Color.error("No account found with this email.");
            return;
        }

        String phone = user.getPhone();
        String maskedPhone = "******" + phone.substring(6);

        while (true) {
            int otp = 1000 + new Random().nextInt(9000);
            Color.info("OTP sent to " + maskedPhone);
            Color.info("(MOCK) OTP is: " + otp); // For testing visibility

            Color.prompt("Enter 4-digit OTP");
            String inputOtp = scanner.nextLine().trim();

            if (inputOtp.equals(String.valueOf(otp))) {
                Color.success("OTP Verified successfully!");
                while (true) {
                    Color.prompt("Enter NEW Password");
                    String newPass = scanner.nextLine().trim();
                    if (!authService.isValidPassword(newPass))
                        continue;

                    Color.prompt("Confirm NEW Password");
                    String confirmPass = scanner.nextLine().trim();

                    if (newPass.equals(confirmPass)) {
                        authService.resetPassword(email, newPass);
                        Color.success("Password reset successfully! You can now login.");
                        return;
                    } else {
                        Color.error("Passwords do not match. Please try again.");
                    }
                }
            } else {
                Color.error("Invalid OTP entered.");
                Color.prompt("Option: [resend] to try again, [cancel] to return");
                String resChoice = scanner.nextLine().trim().toLowerCase();
                if (resChoice.equals("resend"))
                    continue;
                return;
            }
        }
    }

    private void showMainMenu() throws BookingException {
        Color.header("MAIN MENU -- " + currentUser.getUsername());
        Color.menuItem(1, "View Available Routes");
        Color.menuItem(2, "Make a Booking");
        Color.menuItem(3, "Show My Bookings");
        Color.menuItem(4, "Logout");
        System.out.println();
        Color.prompt("Choose option");
        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1 -> viewRoutes();
            case 2 -> makeBooking();
            case 3 -> showMyBookings();
            case 4 -> {
                Color.success("Logged out. See you soon, " + currentUser.getUsername() + "!");
                currentUser = null;
            }
            default -> Color.warn("Invalid choice. Enter 1-4.");
        }
    }

    private void viewRoutes() {
        Color.header("AVAILABLE TRAVEL ROUTES");
        for (Route r : DataStore.ROUTES) {
            r.display();
        }
        System.out.println();
        Color.info("Select a route from the 'Make Booking' menu to proceed.");
    }

    private void makeBooking() throws BookingException {
        Color.header("STEP 0/4 -- SELECT TRAVEL DATE");
        List<LocalDate> nextMondays = new ArrayList<>();
        LocalDate current = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        for (int i = 0; i < 4; i++) {
            nextMondays.add(current);
            current = current.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        }

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (int i = 0; i < nextMondays.size(); i++) {
            Color.menuItem(i + 1, nextMondays.get(i).format(dtf));
        }

        LocalDate selectedDate = null;
        while (selectedDate == null) {
            Color.prompt("Choose travel date (1-4)");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();
                if (choice >= 1 && choice <= 4) {
                    selectedDate = nextMondays.get(choice - 1);
                } else {
                    Color.error("Invalid choice. Please select from 1 to 4.");
                }
            } catch (InputMismatchException e) {
                Color.error("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
        Color.success("Travel Date Selected: " + selectedDate.format(dtf));

        Color.header("STEP 1/4 -- SELECT ROUTE");
        for (Route r : DataStore.ROUTES) {
            r.display();
        }
        System.out.println();
        Route route = null;
        while (route == null) {
            Color.prompt("Enter Route ID (1-" + DataStore.ROUTES.size() + ")");
            try {
                int routeId = scanner.nextInt();
                scanner.nextLine();
                route = DataStore.getRouteById(routeId);
                if (route == null) {
                    Color.error("Invalid route ID. Please select from the list.");
                }
            } catch (InputMismatchException e) {
                Color.error("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
        int routeId = route.getId();
        Color.success("Selected: " + route);

        Color.header("STEP 2/4 -- SELECT TRAVEL MODE");
        List<TravelMode> modes = DataStore.getModesForRoute(routeId);
        if (modes.isEmpty()) {
            Color.error("No travel modes available for this route.");
            return;
        }
        for (int i = 0; i < modes.size(); i++) {
            Color.println(Color.YELLOW_BOLD + "[" + (i + 1) + "]" + Color.RESET);
            modes.get(i).display();
            Color.divider();
        }
        System.out.println();
        TravelMode selectedMode = null;
        while (selectedMode == null) {
            Color.prompt("Choose mode (1-" + modes.size() + ")");
            try {
                int modeIdx = scanner.nextInt();
                scanner.nextLine();
                if (modeIdx >= 1 && modeIdx <= modes.size()) {
                    selectedMode = modes.get(modeIdx - 1);
                } else {
                    Color.error("Invalid choice. Please select from 1 to " + modes.size());
                }
            } catch (InputMismatchException e) {
                Color.error("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
        Color.success("Selected: " + selectedMode.getName() + " -- " + selectedMode.getModeType());

        Color.header("STEP 3/4 -- SELECT ITINERARY(Food + Stay included)");
        Color.info("Route: " + route);
        Color.info("Mode:  " + selectedMode.getName());
        System.out.println();

        List<Itinerary> itineraries = ItineraryGenerator.generate(route);

        for (int i = 0; i < itineraries.size(); i++) {
            Color.println(Color.YELLOW_BOLD + "-- Option " + (i + 1) + " --" + Color.RESET);
            itineraries.get(i).display(selectedDate);
            Color.divider();
        }

        System.out.println();
        Itinerary selectedItinerary = null;
        while (selectedItinerary == null) {
            Color.prompt("Choose itinerary (1-" + itineraries.size() + ")");
            try {
                int itIdx = scanner.nextInt();
                scanner.nextLine();
                if (itIdx >= 1 && itIdx <= itineraries.size()) {
                    selectedItinerary = itineraries.get(itIdx - 1);
                } else {
                    Color.error("Invalid choice. Please select from 1 to " + itineraries.size());
                }
            } catch (InputMismatchException e) {
                Color.error("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
        Color.success("Selected: " + selectedItinerary.toSummary());

        Color.header("STEP 4/4 -- SEATS & PAYMENT");
        Color.info("Available seats: " + selectedMode.getSeatsAvailable());
        int seats = 0;
        while (seats <= 0 || seats > selectedMode.getSeatsAvailable()) {
            Color.prompt("Number of seats");
            try {
                seats = scanner.nextInt();
                scanner.nextLine();
                if (seats <= 0) {
                    Color.error("Seats must be at least 1.");
                } else if (seats > selectedMode.getSeatsAvailable()) {
                    Color.error("Only " + selectedMode.getSeatsAvailable() + " seats available.");
                }
            } catch (InputMismatchException e) {
                Color.error("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }

        Booking booking = bookingService.createBooking(
                currentUser.getEmail(), route, selectedMode, selectedItinerary, seats, selectedDate);

        System.out.println();
        Color.divider();
        Color.println(Color.WHITE_BOLD + "PRICE BREAKDOWN" + Color.RESET);
        Color.price("Travel price/seat", selectedMode.getPricePerSeat());
        Color.price("Itinerary price/seat", selectedItinerary.getPrice());
        Color.price("Combined/seat", selectedMode.getPricePerSeat() + selectedItinerary.getPrice());
        Color.println(Color.YELLOW + "Seats: " + Color.WHITE_BOLD + seats + Color.RESET);
        Color.divider();
        Color.price("TOTAL AMOUNT", booking.getTotalPrice());
        Color.divider();

        Color.info("Choose Payment Method:");
        Color.menuItem(1, "UPI (PhonePe, Paytm, GPay, etc.)");
        Color.menuItem(2, "Credit/Debit Card");
        System.out.println();
        PaymentService selectedPayment = null;
        while (selectedPayment == null) {
            Color.prompt("Select payment option (1-2)");
            try {
                int payChoice = scanner.nextInt();
                scanner.nextLine();
                if (payChoice == 1) {
                    selectedPayment = new UPIPayment();
                } else if (payChoice == 2) {
                    selectedPayment = new CardPayment();
                } else {
                    Color.error("Invalid choice. Please select 1 or 2.");
                }
            } catch (InputMismatchException e) {
                Color.error("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }

        boolean paid = false;
        if (selectedPayment instanceof UPIPayment) {
            paid = processUPIPayment(currentUser, booking.getTotalPrice());
        } else if (selectedPayment instanceof CardPayment) {
            paid = processCardPayment(currentUser, booking.getTotalPrice());
        }

        if (paid) {
            bookingService.confirmBooking(booking, selectedMode);
            System.out.println();
            Color.header("BOOKING CONFIRMED!");
            booking.display();
        } else {
            Color.error("Booking cancelled due to payment failure.");
        }
    }

    private boolean processUPIPayment(User user, double amount) throws BookingException {
        System.out.println();
        Color.header("UPI PAYMENT GATEWAY");
        Color.println("Choose UPI Provider:");
        Color.menuItem(1, "PhonePe");
        Color.menuItem(2, "Paytm");
        Color.menuItem(3, "Google Pay (GPay)");
        Color.menuItem(4, "SlicePay");

        System.out.println();
        while (true) {
            Color.prompt("Select option (1-4)");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();
                if (choice >= 1 && choice <= 4) {
                    break;
                } else {
                    Color.error("Invalid choice. Please select from 1 to 4.");
                }
            } catch (InputMismatchException e) {
                Color.error("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }

        Color.price("Amount to Pay", amount);
        System.out.println();

        for (int attempt = 1; attempt <= 3; attempt++) {
            Color.prompt("Enter your 4-digit UPI PIN (Attempt " + attempt + "/3)");
            String pin = scanner.nextLine().trim();

            if (pin.isEmpty()) {
                Color.error("UPI PIN cannot be empty.");
                continue;
            }

            Color.print(Color.YELLOW + "[~] Processing UPI payment");
            for (int i = 0; i < 3; i++) {
                try {
                    Thread.sleep(400);
                } catch (InterruptedException ignored) {
                }
                System.out.print(".");
            }
            System.out.println(Color.RESET);

            if (user.validateUpiPin(pin)) {
                Color.success("Payment received successfully!");
                return true;
            } else {
                if (attempt < 3) {
                    Color.error("Incorrect UPI PIN. Please try again.");
                }
            }
        }

        Color.error("Payment FAILED -- Maximum attempts exceeded.");
        return false;
    }

    private boolean processCardPayment(User user, double amount) throws BookingException {
        System.out.println();
        Color.header("SECURE CARD PAYMENT");

        if (user.getCardNumber() == null || !authService.isValidExpiry(user.getCardExpiry())) {
            if (user.getCardNumber() != null) {
                Color.error("This card is expired. Please re-enter card info.");
            } else {
                Color.warn("No card found on file.");
            }
            while (true) {
                Color.prompt("Would you like to add/update a card for this transaction? (y/n)");
                String choice = scanner.nextLine().trim().toLowerCase();
                if (choice.equals("y")) {
                    String card;
                    while (true) {
                        Color.prompt("Enter 16-digit Card Number");
                        card = scanner.nextLine().trim();
                        if (authService.isValidCard(card))
                            break;
                    }

                    String expiry;
                    while (true) {
                        Color.prompt("Enter Valid Thru (MM/YY)");
                        expiry = scanner.nextLine().trim();
                        if (authService.isValidExpiry(expiry))
                            break;
                    }

                    String cvv;
                    while (true) {
                        Color.prompt("Enter 3-digit CVV");
                        cvv = scanner.nextLine().trim();
                        if (authService.isValidCvv(cvv))
                            break;
                    }

                    user.setCardNumber(card);
                    user.setCardExpiry(expiry);
                    user.setCardCvv(cvv);
                    Color.success("Card details updated successfully!");
                    break;
                } else if (choice.equals("n")) {
                    Color.error("No payment method available. Transaction aborted.");
                    return false;
                } else {
                    Color.warn("Invalid choice. Please enter 'y' or 'n'.");
                }
            }
        }

        boolean cvvValid = false;
        while (!cvvValid) {
            Color.prompt("Enter CVV to confirm transaction");
            String inputCvv = scanner.nextLine().trim();
            if (user.validateCardCvv(inputCvv)) {
                cvvValid = true;
            } else {
                Color.error("Invalid CVV. Please try again.");
            }
        }

        String last4 = user.getCardNumber().substring(12);
        Color.info("Paying with Card: XXXX-XXXX-XXXX-" + last4 + " (Exp: " + user.getCardExpiry() + ")");
        Color.price("Amount", amount);
        Color.prompt("Confirm payment? (y/n)");
        if (!scanner.nextLine().trim().toLowerCase().equals("y")) {
            Color.error("Payment cancelled by user.");
            return false;
        }

        String phoneLast4 = user.getPhone().substring(6);
        int otp = 1000 + new Random().nextInt(9000);

        System.out.println();
        Color.warn("OTP SENT: " + Color.BOLD + otp + Color.RESET + Color.YELLOW_BOLD + " (to registered mobile XXXXXX-"
                + phoneLast4 + ")");
        System.out.println();

        for (int i = 1; i <= 3; i++) {
            Color.prompt("Enter 4-digit OTP (Attempt " + i + "/3)");
            String input = scanner.nextLine().trim();
            if (input.equals(String.valueOf(otp))) {
                Color.print(Color.YELLOW + "[~] Verifying OTP and processing");
                for (int j = 0; j < 3; j++) {
                    try {
                        Thread.sleep(400);
                    } catch (InterruptedException e) {
                    }
                    System.out.print(".");
                }
                System.out.println();
                Color.success("Payment of Rs." + String.format("%.2f", amount) + " confirmed!");
                return true;
            } else {
                if (i < 3)
                    Color.error("Incorrect OTP. Please check and try again.");
            }
        }

        Color.error("Card payment FAILED -- Authentication failed.");
        return false;
    }

    private void showMyBookings() {
        Color.header("MY BOOKINGS");
        List<Booking> myBookings = bookingService.getUserBookings(currentUser.getEmail());
        if (myBookings.isEmpty()) {
            Color.warn("You have no bookings yet. Start exploring routes!");
            return;
        }
        Color.println(Color.DIM + "Total bookings: " + myBookings.size() + Color.RESET);
        System.out.println();
        for (Booking b : myBookings) {
            b.display();
        }
    }
}

public class Main {

    static {
        System.out.println();

        System.out.println(Color.CYAN_BOLD +
                "████████╗██████╗  █████╗ ██╗   ██╗███████╗██╗         ██████╗  ██████╗  ██████╗ ██╗  ██╗██╗███╗   ██╗ ██████╗ ");

        System.out.println(Color.CYAN_BOLD +
                "╚══██╔══╝██╔══██╗██╔══██╗██║   ██║██╔════╝██║         ██╔══██╗██╔═══██╗██╔═══██╗██║ ██╔╝██║████╗  ██║██╔════╝ ");

        System.out.println(Color.YELLOW_BOLD +
                "   ██║   ██████╔╝███████║██║   ██║█████╗  ██║         ██████╔╝██║   ██║██║   ██║█████╔╝ ██║██╔██╗ ██║██║  ███╗");

        System.out.println(Color.YELLOW_BOLD +
                "   ██║   ██╔══██╗██╔══██║╚██╗ ██╔╝██╔══╝  ██║         ██╔══██╗██║   ██║██║   ██║██╔═██╗ ██║██║╚██╗██║██║   ██║");

        System.out.println(Color.GREEN_BOLD +
                "   ██║   ██║  ██║██║  ██║ ╚████╔╝ ███████╗███████╗    ██████╔╝╚██████╔╝╚██████╔╝██║  ██╗██║██║ ╚████║╚██████╔╝");

        System.out.println(Color.GREEN_BOLD +
                "   ╚═╝   ╚═╝  ╚═╝╚═╝  ╚═╝  ╚═══╝  ╚══════╝╚══════╝    ╚═════╝  ╚═════╝  ╚═════╝ ╚═╝  ╚═╝╚═╝╚═╝  ╚═══╝ ╚═════╝ ");

        System.out.println(Color.CYAN_BOLD +
                "══════════════════════════════════════════════════════════════════════════════════════════════════════════════");

        System.out.println(Color.DIM +
                "                /^  Smart Travel /^ Delicious Food /^ Seamless Stay/^");

        System.out.println(Color.CYAN_BOLD +
                "══════════════════════════════════════════════════════════════════════════════════════════════════════════════"
                + Color.RESET);

        System.out.println();
    }

    public static void main(String[] args) {
        TravelApp app = new TravelApp();
        app.run();
    }
}
