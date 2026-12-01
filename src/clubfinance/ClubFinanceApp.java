package clubfinance;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;

public class ClubFinanceApp extends JFrame {
    private static final String DATA_FILE = "club_finance_data.csv";

    // Colour palette
    private static final Color BITS_NAVY = new Color(20, 33, 107);
    private static final Color BITS_GOLD = new Color(217, 138, 28);
    private static final Color BITS_RED = new Color(185, 28, 28);
    private static final Color PASS_GREEN = new Color(21, 128, 61);
    private static final Color BG_CANVAS = new Color(248, 249, 251);
    private static final Color BG_WHITE = Color.WHITE;
    private static final Color BORDER_GRAY = new Color(214, 219, 226);
    private static final Color TEXT_DARK = new Color(28, 34, 46);

    // Fonts
    private static final Font FONT_TITLE = new Font("Garamond", Font.BOLD, 24);
    private static final Font FONT_HEADING = new Font("Garamond", Font.BOLD, 16);
    private static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_BOLD_SM = new Font("SansSerif", Font.BOLD, 12);

    private final ArrayList<CampusEvent> events;
    private DefaultTableModel tableModel;
    private JTable eventTable;
    private JLabel summaryLabel;
    private JLabel statusLabel;

    // Form inputs
    private JComboBox<String> categoryBox;
    private JTextField idField, nameField, clubField, dateField, budgetField, extraField;
    private JTextField expDescField, expAmountField, searchField;

    public ClubFinanceApp() {
        setTitle("Club Finance Manager — BITS Pilani Dubai Campus");
        setSize(1220, 660);
        setMinimumSize(new Dimension(1080, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_CANVAS);
        setLayout(new BorderLayout());

        // Load saved CSV data via Singleton StorageManager
        events = StorageManager.getInstance().loadEvents(DATA_FILE);
        if (events.isEmpty()) {
            seedCampusData();
        }

        // Background thread: auto-saves the CSV every 30 s
        Thread autoSaveThread = new Thread(new AutoSaveTask(events, DATA_FILE));
        autoSaveThread.setDaemon(true);
        autoSaveThread.start();

        // Top header and summary strip
        add(buildHeaderSection(), BorderLayout.NORTH);

        // Main workspace
        JPanel workspace = new JPanel(new BorderLayout(12, 10));
        workspace.setBackground(BG_CANVAS);
        workspace.setBorder(new EmptyBorder(10, 14, 12, 14));

        workspace.add(buildLeftPanel(), BorderLayout.WEST);
        workspace.add(buildLedgerPanel(), BorderLayout.CENTER);
        workspace.add(buildBottomToolbar(), BorderLayout.SOUTH);

        add(workspace, BorderLayout.CENTER);
        refreshTable("");
    }

    // Custom Icon for the header badge
    private static class BitsBadgeIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BITS_GOLD);
            g2.fillOval(x, y, 30, 30);
            g2.setColor(BITS_NAVY);
            g2.fillOval(x + 3, y + 3, 24, 24);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Garamond", Font.BOLD, 16));
            g2.drawString("B", x + 10, y + 20);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 30;
        }

        @Override
        public int getIconHeight() {
            return 30;
        }
    }

    private JPanel buildHeaderSection() {
        JPanel container = new JPanel(new BorderLayout());

        // Main Navy Title Banner
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(BITS_NAVY);
        banner.setBorder(new EmptyBorder(10, 18, 10, 18));

        JLabel title = new JLabel("  Club Finance Manager", new BitsBadgeIcon(), JLabel.LEFT);
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("BITS Pilani, Dubai Campus  •  Student Club Budget & Audit Ledger");
        subtitle.setFont(new Font("Garamond", Font.PLAIN, 14));
        subtitle.setForeground(new Color(220, 226, 245));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 1));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(subtitle);

        statusLabel = new JLabel("CSV Storage Ready");
        statusLabel.setFont(FONT_BODY);
        statusLabel.setForeground(new Color(245, 222, 179));

        banner.add(titleBox, BorderLayout.WEST);
        banner.add(statusLabel, BorderLayout.EAST);

        // Gold accent line
        JPanel goldRule = new JPanel();
        goldRule.setBackground(BITS_GOLD);
        goldRule.setPreferredSize(new Dimension(0, 3));

        // Summary strip: totals for all events
        JPanel summaryBar = new JPanel(new BorderLayout());
        summaryBar.setBackground(BG_WHITE);
        summaryBar.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_GRAY),
                new EmptyBorder(7, 18, 7, 18)));

        summaryLabel = new JLabel();
        summaryLabel.setFont(FONT_BOLD_SM);
        summaryLabel.setForeground(BITS_NAVY);
        summaryBar.add(summaryLabel, BorderLayout.WEST);

        JPanel topStack = new JPanel(new BorderLayout());
        topStack.add(banner, BorderLayout.NORTH);
        topStack.add(goldRule, BorderLayout.SOUTH);

        container.add(topStack, BorderLayout.NORTH);
        container.add(summaryBar, BorderLayout.SOUTH);
        return container;
    }

    private JComponent buildLeftPanel() {
        JPanel rail = new JPanel();
        rail.setLayout(new BoxLayout(rail, BoxLayout.Y_AXIS));
        rail.setBackground(BG_CANVAS);

        // Panel 1: Create New Event
        JPanel eventPanel = createSectionBox("1. New Campus Event");
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        categoryBox = new JComboBox<>(new String[] { "Flagship Fest", "Club Workshop", "Charity Fundraiser" });
        idField = new JTextField(nextEventId());
        nameField = new JTextField();
        clubField = new JTextField("Flummoxed");
        dateField = new JTextField("2026-12-06");
        budgetField = new JTextField();
        extraField = new JTextField("0");

        addFormRow(eventPanel, gbc, 1, "Event Type", categoryBox);
        addFormRow(eventPanel, gbc, 2, "Event ID", idField);
        addFormRow(eventPanel, gbc, 3, "Event Name", nameField);
        addFormRow(eventPanel, gbc, 4, "Club Name", clubField);
        addFormRow(eventPanel, gbc, 5, "Date (YYYY-MM-DD)", dateField);
        addFormRow(eventPanel, gbc, 6, "Budget (AED)", budgetField);
        addFormRow(eventPanel, gbc, 7, "Sponsor / Seats / Donations", extraField);

        JButton addEventBtn = makeActionButton("Add Event", BITS_NAVY);
        addEventBtn.addActionListener(e -> handleAddEvent());
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(7, 4, 2, 4);
        eventPanel.add(addEventBtn, gbc);

        // Panel 2: Log Expense
        JPanel expPanel = createSectionBox("2. Log Expense (Select Row First)");
        GridBagConstraints egbc = new GridBagConstraints();
        egbc.insets = new Insets(2, 4, 2, 4);
        egbc.fill = GridBagConstraints.HORIZONTAL;

        expDescField = new JTextField();
        expAmountField = new JTextField();

        addFormRow(expPanel, egbc, 1, "Item Description", expDescField);
        addFormRow(expPanel, egbc, 2, "Amount (AED)", expAmountField);

        JButton logExpBtn = makeActionButton("Record Expense", BITS_GOLD.darker());
        logExpBtn.addActionListener(e -> handleAddExpense());
        egbc.gridx = 0;
        egbc.gridy = 3;
        egbc.gridwidth = 2;
        egbc.insets = new Insets(7, 4, 2, 4);
        expPanel.add(logExpBtn, egbc);

        rail.add(eventPanel);
        rail.add(Box.createVerticalStrut(10));
        rail.add(expPanel);

        // Scroll pane so the forms fit on small screens
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBackground(BG_CANVAS);
        holder.add(rail, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        scroll.setPreferredSize(new Dimension(330, 0));
        return scroll;
    }

    private JPanel createSectionBox(String heading) {
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(BG_WHITE);
        box.setBorder(new CompoundBorder(
                new LineBorder(BORDER_GRAY, 1),
                new EmptyBorder(8, 10, 10, 10)));
        GridBagConstraints h = new GridBagConstraints();
        h.gridx = 0;
        h.gridy = 0;
        h.gridwidth = 2;
        h.anchor = GridBagConstraints.WEST;
        h.insets = new Insets(0, 4, 6, 4);

        JLabel lbl = new JLabel(heading);
        lbl.setFont(FONT_HEADING);
        lbl.setForeground(BITS_NAVY);
        box.add(lbl, h);
        return box;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int gridY, String text, JComponent field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = gridY;
        gbc.weightx = 0.44;
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(TEXT_DARK);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.gridy = gridY;
        gbc.weightx = 0.56;
        field.setFont(FONT_BODY);
        field.setPreferredSize(new Dimension(155, 25));
        panel.add(field, gbc);
    }

    private JPanel buildLedgerPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(BG_WHITE);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_GRAY, 1),
                new EmptyBorder(10, 12, 10, 12)));

        // Top Bar: Heading + Search Filter
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JLabel tableHeading = new JLabel("Campus Club Event Ledger");
        tableHeading.setFont(FONT_HEADING);
        tableHeading.setForeground(BITS_NAVY);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchPanel.setOpaque(false);
        JLabel filterLbl = new JLabel("Filter:");
        filterLbl.setFont(FONT_BODY);
        searchField = new JTextField(16);
        searchField.setFont(FONT_BODY);
        JButton filterBtn = new JButton("Search");
        JButton resetBtn = new JButton("Reset");
        filterBtn.setFont(FONT_BODY);
        resetBtn.setFont(FONT_BODY);

        filterBtn.addActionListener(e -> refreshTable());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable("");
        });

        searchPanel.add(filterLbl);
        searchPanel.add(searchField);
        searchPanel.add(filterBtn);
        searchPanel.add(resetBtn);

        topBar.add(tableHeading, BorderLayout.WEST);
        topBar.add(searchPanel, BorderLayout.EAST);

        // Event table
        String[] cols = { "ID", "Category", "Event Name", "Club", "Date", "Budget", "Spent", "Remaining", "Net Balance", "Audit" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        eventTable = new JTable(tableModel);
        eventTable.setRowHeight(27);
        eventTable.setFont(FONT_BODY);
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventTable.setGridColor(new Color(235, 238, 243));
        eventTable.setShowHorizontalLines(true);
        eventTable.setShowVerticalLines(false);

        JTableHeader header = eventTable.getTableHeader();
        header.setFont(FONT_BOLD_SM);
        header.setBackground(new Color(238, 241, 248));
        header.setForeground(BITS_NAVY);

        int[] widths = { 45, 130, 175, 105, 90, 75, 70, 80, 85, 60 };
        for (int i = 0; i < widths.length; i++) {
            eventTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Audit column: green PASS, red FLAG
        eventTable.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                cell.setFont(FONT_BOLD_SM);
                if (!sel) {
                    cell.setForeground("PASS".equals(String.valueOf(val)) ? PASS_GREEN : BITS_RED);
                }
                return cell;
            }
        });

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(eventTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottomToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        bar.setBackground(BG_WHITE);
        bar.setBorder(new LineBorder(BORDER_GRAY, 1));

        JButton sortDateBtn = new JButton("Sort by Date");
        JButton sortBudgetBtn = new JButton("Sort by Budget");
        JButton sortRemBtn = new JButton("Sort by Remaining");
        JButton auditBtn = new JButton("Inspect Audit & Receipts");
        JButton exportTxtBtn = new JButton("Export Audit (.txt)");
        JButton deleteBtn = new JButton("Delete Event");
        JButton saveBtn = makeActionButton("Save CSV Now", BITS_NAVY);

        Font btnFont = new Font("SansSerif", Font.PLAIN, 11);
        for (JButton b : new JButton[] { sortDateBtn, sortBudgetBtn, sortRemBtn, auditBtn, exportTxtBtn, deleteBtn }) {
            b.setFont(btnFont);
        }
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 11));

        sortDateBtn.addActionListener(e -> {
            synchronized (events) {
                Collections.sort(events);
            }
            refreshTable();
            statusLabel.setText("Sorted by Date");
        });
        sortBudgetBtn.addActionListener(e -> {
            synchronized (events) {
                Collections.sort(events, new BudgetComparator());
            }
            refreshTable();
            statusLabel.setText("Sorted by Budget");
        });
        sortRemBtn.addActionListener(e -> {
            synchronized (events) {
                Collections.sort(events, new RemainingFundsComparator());
            }
            refreshTable();
            statusLabel.setText("Sorted by Remaining Funds");
        });
        auditBtn.addActionListener(e -> showSelectedAudit());
        exportTxtBtn.addActionListener(e -> handleExportAuditTxt());
        deleteBtn.addActionListener(e -> handleDeleteEvent());
        saveBtn.addActionListener(e -> saveDataNow());

        bar.add(sortDateBtn);
        bar.add(sortBudgetBtn);
        bar.add(sortRemBtn);
        bar.add(auditBtn);
        bar.add(exportTxtBtn);
        bar.add(deleteBtn);
        bar.add(saveBtn);
        return bar;
    }

    private JButton makeActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD_SM);
        btn.setFocusPainted(false);
        return btn;
    }

    private String nextEventId() {
        int max = 0;
        synchronized (events) {
            for (CampusEvent e : events) {
                String digits = e.getEventId().replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) {
                    try {
                        max = Math.max(max, Integer.parseInt(digits));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return String.format("E%02d", max + 1);
    }

    private CampusEvent getSelectedEvent() {
        int row = eventTable.getSelectedRow();
        if (row == -1) {
            return null;
        }
        String selectedId = (String) tableModel.getValueAt(row, 0);
        synchronized (events) {
            for (CampusEvent e : events) {
                if (e.getEventId().equals(selectedId)) {
                    return e;
                }
            }
        }
        return null;
    }

    private void handleAddEvent() {
        try {
            String cat = (String) categoryBox.getSelectedItem();
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String club = clubField.getText().trim();
            String date = dateField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || club.isEmpty() || date.isEmpty()) {
                throw new InvalidTransactionException("Please fill in ID, Event Name, Club Name, and Date.");
            }
            if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
                throw new InvalidTransactionException("Date must be YYYY-MM-DD, e.g. 2026-12-06.");
            }
            synchronized (events) {
                for (CampusEvent existing : events) {
                    if (existing.getEventId().equalsIgnoreCase(id)) {
                        throw new InvalidTransactionException("Event ID '" + id + "' already exists! Use a unique ID.");
                    }
                }
            }

            double budget = Double.parseDouble(budgetField.getText().trim());
            double extra = Double.parseDouble(extraField.getText().trim());

            CampusEvent newEvent;
            if ("Flagship Fest".equals(cat)) {
                newEvent = new FlagshipFest(id, name, club, date, budget, extra);
            } else if ("Charity Fundraiser".equals(cat)) {
                newEvent = new CharityFundraiser(id, name, club, date, budget, extra);
            } else {
                newEvent = new ClubWorkshop(id, name, club, date, budget, (int) extra);
            }

            ArrayList<CampusEvent> snapshot;
            synchronized (events) {
                events.add(newEvent);
                snapshot = new ArrayList<>(events);
            }
            StorageManager.getInstance().saveEvents(snapshot, DATA_FILE);
            refreshTable();

            idField.setText(nextEventId());
            nameField.setText("");
            budgetField.setText("");
            extraField.setText("0");
            statusLabel.setText("Saved new event: " + name);
            JOptionPane.showMessageDialog(this, "Event added and saved to CSV.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Budget and Sponsor / Seats / Donations must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidTransactionException | IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddExpense() {
        CampusEvent target = getSelectedEvent();
        if (target == null) {
            JOptionPane.showMessageDialog(this, "Select an event row in the ledger first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String desc = expDescField.getText().trim();
            if (desc.isEmpty()) {
                throw new InvalidTransactionException("Expense description cannot be blank.");
            }
            double amt = Double.parseDouble(expAmountField.getText().trim());

            ArrayList<CampusEvent> snapshot;
            synchronized (events) {
                target.addExpense(desc, amt);
                snapshot = new ArrayList<>(events);
            }
            StorageManager.getInstance().saveEvents(snapshot, DATA_FILE);
            refreshTable();

            expDescField.setText("");
            expAmountField.setText("");
            statusLabel.setText("Logged AED " + String.format("%.2f", amt) + " under " + target.getEventId());
            JOptionPane.showMessageDialog(this,
                    "Expense recorded.\nRemaining Budget: AED " + String.format("%.2f", target.getRemainingBudget()),
                    "Expense Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric amount.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (InsufficientFundsException | InvalidTransactionException | IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transaction Blocked", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String buildFullAuditText(CampusEvent target) {
        StringBuilder sb = new StringBuilder(target.generateAuditSummary());
        sb.append("\n\n--- Itemized Receipts ---\n");
        if (target.getExpenseList().isEmpty()) {
            sb.append("No expenses recorded yet.");
        } else {
            for (CampusEvent.ExpenseItem item : target.getExpenseList()) {
                sb.append("• ").append(item.getDetails()).append("\n");
            }
        }
        return sb.toString();
    }

    private void showSelectedAudit() {
        CampusEvent target = getSelectedEvent();
        if (target == null) {
            JOptionPane.showMessageDialog(this, "Select an event row first to inspect its audit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, buildFullAuditText(target), "Auditable Compliance Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleExportAuditTxt() {
        CampusEvent target = getSelectedEvent();
        if (target == null) {
            JOptionPane.showMessageDialog(this, "Select an event row first to export its audit receipt.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String fileName = "Audit_" + target.getEventId() + ".txt";
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            out.println(buildFullAuditText(target));
            statusLabel.setText("Exported: " + fileName);
            JOptionPane.showMessageDialog(this, "Audit report saved to " + fileName, "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteEvent() {
        CampusEvent target = getSelectedEvent();
        if (target == null) {
            JOptionPane.showMessageDialog(this, "Select an event row first to delete it.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete event '" + target.getEventName() + "' (" + target.getEventId() + ")?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            ArrayList<CampusEvent> snapshot;
            synchronized (events) {
                events.remove(target);
                snapshot = new ArrayList<>(events);
            }
            StorageManager.getInstance().saveEvents(snapshot, DATA_FILE);
            refreshTable();
            idField.setText(nextEventId());
            statusLabel.setText("Deleted event: " + target.getEventId());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error updating CSV: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveDataNow() {
        try {
            ArrayList<CampusEvent> snapshot;
            synchronized (events) {
                snapshot = new ArrayList<>(events);
            }
            StorageManager.getInstance().saveEvents(snapshot, DATA_FILE);
            statusLabel.setText("Saved manually to " + DATA_FILE);
            JOptionPane.showMessageDialog(this, "All club records saved to " + DATA_FILE, "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        refreshTable(searchField.getText().trim());
    }

    private void refreshTable(String query) {
        tableModel.setRowCount(0);
        double totalBudget = 0, totalSpent = 0, totalRem = 0, totalNet = 0;
        String q = query.toLowerCase();

        synchronized (events) {
            for (CampusEvent e : events) {
                totalBudget += e.getAllocatedBudget();
                totalSpent += e.getTotalExpenses();
                totalRem += e.getRemainingBudget();
                totalNet += e.calculateNetBalance();

                if (!q.isEmpty() && !e.getClubName().toLowerCase().contains(q)
                        && !e.getEventName().toLowerCase().contains(q)) {
                    continue;
                }

                tableModel.addRow(new Object[] {
                        e.getEventId(),
                        e.getEventCategory(),
                        e.getEventName(),
                        e.getClubName(),
                        e.getEventDate(),
                        String.format("%.2f", e.getAllocatedBudget()),
                        String.format("%.2f", e.getTotalExpenses()),
                        String.format("%.2f", e.getRemainingBudget()),
                        String.format("%.2f", e.calculateNetBalance()),
                        e.isCompliant() ? "PASS" : "FLAG"
                });
            }
        }

        summaryLabel.setText(String.format(
                "Events: %d   |   Allocated: AED %,.2f   |   Spent: AED %,.2f   |   Remaining: AED %,.2f   |   Net Pool: AED %,.2f",
                events.size(), totalBudget, totalSpent, totalRem, totalNet));
    }

    private void seedCampusData() {
        try {
            FlagshipFest f1 = new FlagshipFest("E01", "BitNBuild Hackathon", "GDGoC BPDC", "2026-12-10", 3000, 1500);
            f1.addExpense("Cloud Credits & Swag", 1200);
            ClubWorkshop w1 = new ClubWorkshop("E02", "Vibe Coding 101", "GDGoC BPDC", "2026-11-28", 400, 102);
            w1.addExpense("Refreshments & Printing", 250);
            CharityFundraiser c1 = new CharityFundraiser("E03", "Quiz For A Cause", "Flummoxed", "2026-12-02", 600, 950);
            c1.addExpense("Buzzer Setup & Prizes", 320);
            FlagshipFest f2 = new FlagshipFest("E04", "Designathon", "OhCrop", "2026-12-14", 2200, 800);

            events.add(f1);
            events.add(w1);
            events.add(c1);
            events.add(f2);
            StorageManager.getInstance().saveEvents(events, DATA_FILE);
        } catch (Exception ex) {
            System.err.println("Seed failed: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new ClubFinanceApp().setVisible(true));
    }
}