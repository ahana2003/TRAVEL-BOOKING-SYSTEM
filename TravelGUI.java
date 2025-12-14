// TravelGUI.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.net.*;
import java.util.List;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class TravelGUI extends JFrame {
    DefaultTableModel model;
    BookingManager manager;
    String username;

    // toggle for dark/light background
    private boolean useNavy = false;

    public TravelGUI(String user){
        this.username = user;
        this.manager = new BookingManager("bookings.txt");
        initUI();
    }

    private void initUI(){
        setTitle("Jetly – Travel Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 660);
        setLocationRelativeTo(null);
        setResizable(false);

        // background panel (will draw navy or light-blue depending on toggle)
        JPanel bgPanel = new JPanel(){
            @Override
            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Color top = useNavy ? new Color(2,6,40) : new Color(173,216,230);
                Color bottom = useNavy ? new Color(8,24,63) : new Color(135,206,235);
                GradientPaint gp = new GradientPaint(0,0, top, 0, getHeight(), bottom);
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        bgPanel.setLayout(null);
        setContentPane(bgPanel);

        // Title and user label
        JLabel title = new JLabel("Jetly");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setBounds(20, 12, 200, 36);
        bgPanel.add(title);

        JLabel welcome = new JLabel("Welcome, " + username);
        welcome.setBounds(800, 12, 180, 30);
        welcome.setForeground(Color.WHITE);
        bgPanel.add(welcome);

        // Light/Dark toggle
        JButton toggleBtn = new JButton("Toggle Theme");
        toggleBtn.setBounds(680, 12, 110, 30);
        bgPanel.add(toggleBtn);
        toggleBtn.addActionListener(e -> {
            useNavy = !useNavy;
            repaint();
        });

        // Load icons from online URL
        ImageIcon flightIcon = loadIcon("https://img.icons8.com/ios-filled/50/00ff00/airplane-take-off.png", 26,26);
        ImageIcon hotelIcon  = loadIcon("https://img.icons8.com/ios-filled/50/00ff00/hotel-check-in.png", 26,26);
        ImageIcon carIcon    = loadIcon("https://img.icons8.com/ios-filled/50/00ff00/car--v1.png", 26,26);
        ImageIcon saveIcon   = loadIcon("https://img.icons8.com/ios-filled/50/00ff00/save--v1.png", 20,20);

        // Left panel: form
        JPanel left = new JPanel();
        left.setBounds(20,70,320,560);
        left.setOpaque(false);
        left.setLayout(null);
        bgPanel.add(left);

        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(new Color(255,255,255,30));
        card.setBounds(0,0,320,320);
        left.add(card);

        JLabel formLbl = new JLabel("New Booking");
        formLbl.setForeground(Color.WHITE);
        formLbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        formLbl.setBounds(12,12,200,28);
        card.add(formLbl);

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Flight","Hotel","Transport"});
        typeCombo.setBounds(12,62,296,34);
        card.add(typeCombo);

        JTextField detailsField = new JTextField();
        detailsField.setBounds(12,112,296,34);
        detailsField.setToolTipText("E.g. Delhi -> Mumbai, 2 nights, Sedan");
        card.add(detailsField);

        JButton bookBtn = new JButton("Book Now", saveIcon);
        bookBtn.setBounds(12,162,296,44);
        stylePrimary(bookBtn);
        card.add(bookBtn);

        JLabel hint = new JLabel("Click 'Load History' to view saved bookings");
        hint.setForeground(new Color(200,220,255));
        hint.setBounds(12,220,300,22);
        card.add(hint);

        // Small placeholder for icons (example)
        JLabel iconsLbl = new JLabel();
        iconsLbl.setBounds(0,340,320,120);
        iconsLbl.setHorizontalAlignment(SwingConstants.CENTER);
        left.add(iconsLbl);

        // Right panel: table and controls
        JPanel right = new JPanel();
        right.setBounds(360,70,610,560);
        right.setOpaque(false);
        right.setLayout(null);
        bgPanel.add(right);

        String[] cols = {"ID","User","Type","Details","When"};
        model = new DefaultTableModel(cols,0) {
            @Override public boolean isCellEditable(int row, int col){ return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(10,10,590,420);
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        right.add(sp);

        JButton viewBtn = new JButton("View");
        JButton historyBtn = new JButton("Load History");
        JButton exportBtn = new JButton("Export Info");

        viewBtn.setBounds(10,440,120,40);
        historyBtn.setBounds(140,440,150,40);
        exportBtn.setBounds(310,440,140,40);

        styleSecondary(viewBtn);
        styleSecondary(historyBtn);
        styleSecondary(exportBtn);

        right.add(viewBtn);
        right.add(historyBtn);
        right.add(exportBtn);

        // Load existing bookings
        refreshTable();

        // Button actions
        bookBtn.addActionListener(e -> {
            String type = (String) typeCombo.getSelectedItem();
            String details = detailsField.getText().trim();
            if(details.isEmpty()){
                JOptionPane.showMessageDialog(this, "Please enter booking details.");
                return;
            }
            String id = "BK" + System.currentTimeMillis();
            Booking b = new Booking(id, username, type, details);
            manager.saveBooking(b);
            addBookingToTable(b);
            detailsField.setText("");
            flashButton(bookBtn);
            JOptionPane.showMessageDialog(this, "Booking saved!");
        });

        historyBtn.addActionListener(e -> {
            refreshTable();
            flashButton(historyBtn);
        });

        viewBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row == -1){
                JOptionPane.showMessageDialog(this, "Select a booking row first.");
                return;
            }
            String info = "ID: " + model.getValueAt(row,0) + "\nUser: " + model.getValueAt(row,1)
                    + "\nType: " + model.getValueAt(row,2) + "\nDetails: " + model.getValueAt(row,3)
                    + "\nWhen: " + model.getValueAt(row,4);
            JOptionPane.showMessageDialog(this, info, "Booking Details", JOptionPane.INFORMATION_MESSAGE);
        });

        exportBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Bookings saved to file 'bookings.txt' in application folder.");
        });

        // Add quick access to history window
        JButton historyWindowBtn = new JButton("Open History Window");
        historyWindowBtn.setBounds(480,12,160,28);
        bgPanel.add(historyWindowBtn);
        historyWindowBtn.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> new HistoryFrame(manager));
        });

        setVisible(true);
    }

    // load icon from URL safely; returns empty icon if fails
    private ImageIcon loadIcon(String urlStr, int w, int h){
        try{
            URL url = new URL(urlStr);
            BufferedImage img = ImageIO.read(url);
            if(img == null) return new ImageIcon();
            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch(Exception e){
            return new ImageIcon();
        }
    }

    private void addBookingToTable(Booking b){
        model.addRow(new Object[]{b.id, b.user, b.type, b.details, b.dateTime});
    }

    private void refreshTable(){
        model.setRowCount(0);
        List<Booking> all = manager.loadAll();
        for(Booking b : all) addBookingToTable(b);
    }

    // styles
    private void stylePrimary(JButton b){
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBackground(new Color(40,200,120));
        b.setOpaque(true);
        b.setBorder(BorderFactory.createLineBorder(new Color(10,150,80),2));
        b.setForeground(Color.WHITE);
        addHoverEffect(b);
    }

    private void styleSecondary(JButton b){
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setBackground(new Color(220,240,255,20));
        b.setOpaque(true);
        b.setBorder(BorderFactory.createLineBorder(new Color(160,200,255,120),1));
        b.setForeground(Color.WHITE);
        addHoverEffect(b);
    }

    private void addHoverEffect(JButton b){
        b.addMouseListener(new MouseAdapter(){
            Timer t;
            int glow = 0;
            public void mouseEntered(MouseEvent e){
                t = new Timer(12, ev -> {
                    glow = Math.min(10, glow+1);
                    b.setBorder(BorderFactory.createLineBorder(new Color(255,255,255, Math.min(200, 40 + glow*16)), 1 + glow/3));
                });
                t.start();
            }
            public void mouseExited(MouseEvent e){
                if(t!=null) t.stop();
                b.setBorder(UIManager.getBorder("Button.border"));
            }
        });
    }

    private void flashButton(JButton b){
        Color orig = b.getBackground();
        Timer t = new Timer(80, null);
        final int[] cnt = {0};
        t.addActionListener(ev -> {
            if(cnt[0]++ % 2 == 0) b.setBackground(orig.brighter()); else b.setBackground(orig.darker());
            if(cnt[0] > 5){ b.setBackground(orig); t.stop(); }
        });
        t.start();
    }
}
