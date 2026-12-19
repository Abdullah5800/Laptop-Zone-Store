import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;

public class LaptopStore {
    static final Color BLUE = new Color(37, 99, 235), DARK = new Color(17, 24, 39),
            GREY = new Color(107, 114, 128), BG = new Color(243, 244, 246),
            RED = new Color(220, 38, 38), GREEN = new Color(22, 163, 74);

    static class Laptop {
        String name, category, specs;
        int price, stock;
        Color color;
        Laptop(String n, String c, String s, int p, int st, Color col) {
            name = n; category = c; specs = s; price = p; stock = st; color = col;
        }
    }

    static class Item {
        Laptop laptop;
        int qty = 1;
        Item(Laptop l) { laptop = l; }
    }

    final List<Laptop> laptops = Arrays.asList(
        new Laptop("Lenovo IdeaPad 3", "Student", "Core i5, 8 GB RAM, 512 GB SSD, 15.6 in", 520, 6, new Color(96, 165, 250)),
        new Laptop("HP Pavilion 14", "Student", "Ryzen 5, 16 GB RAM, 512 GB SSD, 14 in", 640, 4, new Color(52, 211, 153)),
        new Laptop("Dell XPS 13", "Business", "Core i7, 16 GB RAM, 512 GB SSD, 13.4 in", 1199, 3, new Color(148, 163, 184)),
        new Laptop("MacBook Air 13", "Business", "Apple M-series, 16 GB RAM, 256 GB SSD", 999, 5, new Color(167, 139, 250)),
        new Laptop("ASUS TUF A15", "Gaming", "Ryzen 7, RTX 4060, 16 GB RAM, 1 TB SSD", 1150, 2, new Color(251, 146, 60)),
        new Laptop("Acer Nitro V 15", "Gaming", "Core i5, RTX 4050, 16 GB RAM, 512 GB SSD", 849, 0, new Color(248, 113, 113)));

    final Map<String, String> users = new HashMap<>();
    final List<Item> cart = new ArrayList<>();
    final List<String> orders = new ArrayList<>();
    String user, category = "All", query = "";
    int sort = 0;

    final JFrame frame = new JFrame("LapZone");
    final JPanel root = new JPanel(new BorderLayout());
    final JLabel toast = new JLabel(" ", SwingConstants.CENTER);
    final javax.swing.Timer toastTimer = new javax.swing.Timer(2500, e -> toast.setText(" "));

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LaptopStore().start());
    }

    void start() {
        users.put("demo", "1234");
        toastTimer.setRepeats(false);
        toast.setForeground(GREEN);
        toast.setFont(font(Font.BOLD, 13));
        root.setBackground(BG);
        root.setPreferredSize(new Dimension(390, 700));
        frame.setContentPane(root);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        showLogin();
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    void showLogin() {
        Column c = new Column();
        c.add(Box.createVerticalStrut(60));
        add(c, label("LapZone", 36, Font.BOLD, BLUE));
        add(c, label("Find the right laptop for you", 14, Font.PLAIN, GREY));
        c.add(Box.createVerticalStrut(30));
        JTextField name = field(new JTextField());
        JPasswordField pass = (JPasswordField) field(new JPasswordField());
        add(c, label("Username", 13, Font.BOLD, DARK));
        add(c, name);
        add(c, label("Password", 13, Font.BOLD, DARK));
        add(c, pass);
        JLabel error = label(" ", 12, Font.PLAIN, RED);
        add(c, error);
        JButton login = button("Log in", BLUE, e -> {
            String u = name.getText().trim();
            if (users.containsKey(u) && users.get(u).equals(new String(pass.getPassword()))) {
                user = u;
                showHome();
            } else error.setText("Wrong username or password. Please try again.");
        });
        add(c, login);
        add(c, button("Create account", GREY, e -> {
            String u = name.getText().trim(), p = new String(pass.getPassword());
            if (u.length() < 3 || p.length() < 4) error.setText("Use 3+ letters for name, 4+ for password.");
            else if (users.containsKey(u)) error.setText("This username is taken. Try another one.");
            else {
                users.put(u, p);
                user = u;
                showHome();
                notice("Account created. Welcome!");
            }
        }));
        add(c, label("Demo account: demo / 1234", 12, Font.PLAIN, GREY));
        render(null, null, c, false);
        frame.getRootPane().setDefaultButton(login);
    }

    void showHome() {
        Column c = new Column(), list = new Column();
        list.setBorder(null);
        JTextField search = field(new JTextField(query));
        search.setToolTipText("Search by name or specification");
        search.getDocument().addDocumentListener(new DocumentListener() {
            void update() { query = search.getText(); fill(list); }
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
        });
        add(c, label("Search laptops", 13, Font.BOLD, DARK));
        add(c, search);
        JPanel chips = new JPanel(new GridLayout(1, 4, 6, 0));
        chips.setOpaque(false);
        for (String cat : new String[]{"All", "Student", "Business", "Gaming"}) {
            JButton b = button(cat, cat.equals(category) ? BLUE : GREY, e -> { category = cat; showHome(); });
            b.setMargin(new Insets(0, 0, 0, 0));
            chips.add(b);
        }
        add(c, chips);
        JComboBox<String> box = new JComboBox<>(new String[]{"Recommended", "Price: low to high", "Price: high to low"});
        box.setSelectedIndex(sort);
        box.addActionListener(e -> { sort = box.getSelectedIndex(); fill(list); });
        add(c, box);
        fill(list);
        add(c, list);
        render("Hello, " + user, null, c, true);
    }

    void fill(Column list) {
        list.removeAll();
        List<Laptop> found = new ArrayList<>();
        for (Laptop l : laptops)
            if ((category.equals("All") || l.category.equals(category))
                    && (l.name + " " + l.specs).toLowerCase().contains(query.trim().toLowerCase()))
                found.add(l);
        if (sort == 1) found.sort((a, b) -> a.price - b.price);
        if (sort == 2) found.sort((a, b) -> b.price - a.price);
        if (found.isEmpty()) add(list, label("No laptops found. Try another word or tap All.", 13, Font.PLAIN, GREY));
        for (Laptop l : found) {
            JPanel card = card();
            card.add(new Picture(l.color, 90, 70), BorderLayout.WEST);
            Column info = new Column();
            info.setBorder(null);
            add(info, label(l.name, 15, Font.BOLD, DARK));
            add(info, label("$" + l.price + (l.stock == 0 ? "  -  Out of stock" : ""), 14, Font.BOLD, l.stock == 0 ? RED : BLUE));
            add(info, button("View details", BLUE, e -> showDetails(l)));
            card.add(info);
            add(list, card);
        }
        list.revalidate();
        list.repaint();
    }

    void showDetails(Laptop l) {
        Column c = new Column();
        add(c, new Picture(l.color, 340, 210));
        add(c, label(l.name, 22, Font.BOLD, DARK));
        add(c, label("$" + l.price, 24, Font.BOLD, BLUE));
        add(c, label("<html><body style='width:230px'>" + l.specs + "</body></html>", 14, Font.PLAIN, DARK));
        add(c, label("Category: " + l.category, 13, Font.PLAIN, GREY));
        add(c, label(l.stock > 0 ? "In stock: " + l.stock : "Out of stock", 13, Font.BOLD, l.stock > 0 ? GREEN : RED));
        JButton buy = button("Add to cart", BLUE, e -> {
            addToCart(l);
            showDetails(l);
        });
        buy.setEnabled(l.stock > 0); 
        add(c, buy);
        render("Details", this::showHome, c, true);
    }

    void addToCart(Laptop l) {
        for (Item i : cart)
            if (i.laptop == l) {
                if (i.qty < l.stock) { i.qty++; notice(l.name + " added to cart"); }
                else JOptionPane.showMessageDialog(frame, "Only " + l.stock + " available in stock.");
                return;
            }
        cart.add(new Item(l));
        notice(l.name + " added to cart");
    }

    void showCart() {
        Column c = new Column();
        if (cart.isEmpty()) {
            add(c, label("Your cart is empty.", 18, Font.BOLD, DARK));
            add(c, button("Browse laptops", BLUE, e -> showHome()));
        }
        for (Item i : cart) {
            JPanel card = card();
            Column info = new Column();
            info.setBorder(null);
            add(info, label(i.laptop.name, 15, Font.BOLD, DARK));
            add(info, label("$" + i.laptop.price + " x " + i.qty, 13, Font.PLAIN, GREY));
            JPanel row = new JPanel(new GridLayout(1, 3, 6, 0));
            row.setOpaque(false);
            JButton minus = button("-", GREY, e -> { i.qty--; showCart(); });
            minus.setEnabled(i.qty > 1);
            JButton plus = button("+", GREY, e -> { i.qty++; showCart(); });
            plus.setEnabled(i.qty < i.laptop.stock);
            row.add(minus);
            row.add(plus);
            row.add(button("Remove", RED, e -> {
                if (confirm("Remove " + i.laptop.name + " from your cart?")) {
                    cart.remove(i);
                    showCart();
                }
            }));
            add(info, row);
            card.add(info);
            add(c, card);
        }
        if (!cart.isEmpty()) {
            add(c, label("Total: $" + total(), 22, Font.BOLD, DARK));
            add(c, button("Checkout", BLUE, e -> showCheckout()));
        }
        render("My Cart", this::showHome, c, true);
    }

    void showCheckout() {
        Column c = new Column();
        add(c, label("Step 2 of 3: Delivery details", 13, Font.BOLD, BLUE));
        JProgressBar bar = new JProgressBar(0, 3);
        bar.setValue(2);
        add(c, bar);
        JTextField name = field(new JTextField(user)), phone = field(new JTextField()), address = field(new JTextField());
        add(c, label("Full name", 13, Font.BOLD, DARK));
        add(c, name);
        add(c, label("Phone number (10-15 digits)", 13, Font.BOLD, DARK));
        add(c, phone);
        add(c, label("Address", 13, Font.BOLD, DARK));
        add(c, address);
        JRadioButton cash = new JRadioButton("Cash on delivery", true), card = new JRadioButton("Card on delivery");
        ButtonGroup group = new ButtonGroup();
        for (JRadioButton r : new JRadioButton[]{cash, card}) {
            r.setOpaque(false);
            group.add(r);
            add(c, r);
        }
        add(c, label("Total to pay: $" + total(), 18, Font.BOLD, DARK));
        JLabel error = label(" ", 12, Font.PLAIN, RED);
        add(c, error);
        add(c, button("Place order", GREEN, e -> {
            if (name.getText().trim().isEmpty()) error.setText("Please enter your full name.");
            else if (!phone.getText().trim().matches("\\d{10,15}")) error.setText("Phone must be 10 to 15 digits, no spaces.");
            else if (address.getText().trim().length() < 5) error.setText("Please enter a complete address.");
            else if (confirm("Place this order for $" + total() + "?")) {
                StringBuilder s = new StringBuilder("Order #" + (1001 + orders.size()) + " - $" + total());
                s.append(" - ").append(cash.isSelected() ? "Cash" : "Card");
                for (Item i : cart) {
                    s.append("<br>").append(i.qty).append(" x ").append(i.laptop.name);
                    i.laptop.stock -= i.qty;
                }
                orders.add(s.toString());
                cart.clear();
                showOrders();
                notice("Order placed successfully!");
            }
        }));
        render("Checkout", this::showCart, c, true);
    }

    void showOrders() {
        Column c = new Column();
        if (orders.isEmpty()) add(c, label("You have no orders yet.", 16, Font.PLAIN, GREY));
        for (String o : orders) {
            JPanel card = card();
            card.add(label("<html>" + o + "</html>", 14, Font.PLAIN, DARK));
            add(c, card);
        }
        add(c, button("Help", GREY, e -> JOptionPane.showMessageDialog(frame,
                "1. Choose a laptop and tap View details.\n2. Tap Add to cart.\n"
                + "3. Open Cart and tap Checkout.\n4. Enter your details and place the order.")));
        add(c, button("Log out", RED, e -> {
            if (confirm("Log out? Your cart will be cleared.")) {
                cart.clear();
                orders.clear();
                query = "";
                category = "All";
                showLogin();
            }
        }));
        render("My Orders", this::showHome, c, true);
    }

    void render(String title, Runnable back, Column body, boolean nav) {
        root.removeAll();
        if (title != null) {
            JPanel top = new JPanel(new BorderLayout(10, 0));
            top.setBackground(Color.WHITE);
            top.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            if (back != null) top.add(button("< Back", GREY, e -> back.run()), BorderLayout.WEST);
            top.add(label(title, 18, Font.BOLD, DARK));
            root.add(top, BorderLayout.NORTH);
        }
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);
        bottom.add(toast, BorderLayout.NORTH);
        if (nav) {
            int count = 0;
            for (Item i : cart) count += i.qty;
            JPanel tabs = new JPanel(new GridLayout(1, 3, 6, 0));
            tabs.setOpaque(false);
            tabs.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
            String t = String.valueOf(title);
            tabs.add(button("Home", t.startsWith("Hello") ? BLUE : GREY, e -> showHome()));
            tabs.add(button("Cart (" + count + ")", t.equals("My Cart") ? BLUE : GREY, e -> showCart()));
            tabs.add(button("Orders", t.equals("My Orders") ? BLUE : GREY, e -> showOrders()));
            bottom.add(tabs);
        }
        root.add(bottom, BorderLayout.SOUTH);
        root.revalidate();
        root.repaint();
    }

    int total() {
        int sum = 0;
        for (Item i : cart) sum += i.qty * i.laptop.price;
        return sum;
    }

    void notice(String text) {
        toast.setText(text);
        toastTimer.restart();
    }

    boolean confirm(String text) {
        return JOptionPane.showConfirmDialog(frame, text, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    static void add(JPanel column, JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c instanceof Column ? Integer.MAX_VALUE : c.getPreferredSize().height));
        column.add(c);
        column.add(Box.createVerticalStrut(8));
    }

    static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    static JTextField field(JTextField f) {
        f.setFont(font(Font.PLAIN, 15));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return f;
    }

    static JButton button(String text, Color color, ActionListener action) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(!isEnabled() ? new Color(209, 213, 219)
                        : getModel().isRollover() ? color.darker() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(font(Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(action);
        return b;
    }

    static JPanel card() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        return p;
    }

    static class Column extends JPanel implements Scrollable {
        Column() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 100; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    static class Picture extends JComponent {
        final Color color;
        Picture(Color c, int w, int h) {
            color = c;
            setPreferredSize(new Dimension(w, h));
        }
        protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight();
            g.setColor(DARK);
            g.fillRoundRect(w / 6, h / 8, w * 2 / 3, h * 3 / 5, 10, 10);
            g.setColor(color);
            g.fillRect(w / 6 + 5, h / 8 + 5, w * 2 / 3 - 10, h * 3 / 5 - 10);
            g.setColor(GREY);
            g.fillRoundRect(w / 12, h / 8 + h * 3 / 5, w * 5 / 6, h / 10, 8, 8);
        }
    }
}