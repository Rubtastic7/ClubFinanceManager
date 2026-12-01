package clubfinance;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// SINGLETON DESIGN PATTERN: Guarantees only one file storage controller exists
public class StorageManager {
    private static StorageManager instance;

    private StorageManager() {}

    public static synchronized StorageManager getInstance() {
        if (instance == null) {
            instance = new StorageManager();
        }
        return instance;
    }

    // FILE HANDLING: Saves all events to CSV
    public synchronized void saveEvents(List<CampusEvent> events, String filePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("Category,ID,Name,Club,Date,Budget,Spent,ExtraMetric");
            for (CampusEvent e : events) {
                double extra = 0;
                if (e instanceof FlagshipFest) {
                    extra = ((FlagshipFest) e).getSponsorshipAmount();
                } else if (e instanceof ClubWorkshop) {
                    extra = ((ClubWorkshop) e).getExpectedAttendees();
                } else if (e instanceof CharityFundraiser) {
                    extra = ((CharityFundraiser) e).getDonationsCollected();
                }

                writer.printf("%s,%s,%s,%s,%s,%.2f,%.2f,%.2f%n",
                    e.getEventCategory(),
                    e.getEventId().replace(",", " "),
                    e.getEventName().replace(",", " "),
                    e.getClubName().replace(",", " "),
                    e.getEventDate().replace(",", " "),
                    e.getAllocatedBudget(),
                    e.getTotalExpenses(),
                    extra);
            }
        }
    }

    // FILE HANDLING: Restores events from CSV on startup
    public ArrayList<CampusEvent> loadEvents(String filePath) {
        ArrayList<CampusEvent> list = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine(); // Skip header row
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length < 8) continue;

                String cat = p[0], id = p[1], name = p[2], club = p[3], date = p[4];
                double budget = Double.parseDouble(p[5]);
                double spent = Double.parseDouble(p[6]);
                double extra = Double.parseDouble(p[7]);

                CampusEvent ev;
                if (cat.equals("Flagship Fest")) {
                    ev = new FlagshipFest(id, name, club, date, budget, extra);
                } else if (cat.equals("Charity Fundraiser")) {
                    ev = new CharityFundraiser(id, name, club, date, budget, extra);
                } else {
                    ev = new ClubWorkshop(id, name, club, date, budget, (int) extra);
                }

                if (spent > 0) {
                    ev.addExpense("Restored Saved Expenses", spent);
                }
                list.add(ev);
            }
        } catch (Exception ex) {
            System.err.println("Error loading CSV: " + ex.getMessage());
        }
        return list;
    }
}

// Daemon thread: every 30s, saves the list while holding its lock
class AutoSaveTask implements Runnable {
    private final List<CampusEvent> events;
    private final String filePath;

    public AutoSaveTask(List<CampusEvent> events, String filePath) {
        this.events = events;
        this.filePath = filePath;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(30000);
                synchronized (events) {
                    StorageManager.getInstance().saveEvents(events, filePath);
                }
                System.out.println("[AutoSave] " + java.time.LocalTime.now().withNano(0) + " -> " + filePath);
            } catch (InterruptedException | IOException ignored) {}
        }
    }
}