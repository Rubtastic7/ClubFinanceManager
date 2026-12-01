package clubfinance;

import java.util.ArrayList;

public abstract class CampusEvent implements Auditable, Comparable<CampusEvent> {
    private String eventId;
    private String eventName;
    private String clubName;
    private String eventDate;
    private double allocatedBudget;
    private double totalExpenses;
    private ArrayList<ExpenseItem> expenseList;

    // Non-static inner class representing a single receipt belonging to this event
    public class ExpenseItem {
        private String description;
        private double amount;

        public ExpenseItem(String description, double amount) {
            this.description = description;
            this.amount = amount;
        }

        public String getDescription() {
            return description;
        }

        public double getAmount() {
            return amount;
        }

        public String getDetails() {
            return description + " [" + eventName + "]: AED " + String.format("%.2f", amount);
        }
    }

    public CampusEvent(String eventId, String eventName, String clubName, String eventDate, double allocatedBudget)
            throws InvalidTransactionException {
        if (!Double.isFinite(allocatedBudget) || allocatedBudget < 0) {
            throw new InvalidTransactionException("Budget must be a valid, non-negative amount!");
        }
        this.eventId = eventId;
        this.eventName = eventName;
        this.clubName = clubName;
        this.eventDate = eventDate;
        this.allocatedBudget = allocatedBudget;
        this.totalExpenses = 0.0;
        this.expenseList = new ArrayList<>();
    }

    public void addExpense(String description, double amount)
            throws InsufficientFundsException, InvalidTransactionException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidTransactionException("Expense amount must be greater than zero!");
        }
        // Round to whole fils so binary rounding (e.g. 0.1 + 0.2) cannot block an exact payment
        double newTotal = Math.round((this.totalExpenses + amount) * 100) / 100.0;
        if (newTotal > this.allocatedBudget) {
            throw new InsufficientFundsException(
                    "Budget Exceeded! Remaining: AED " + String.format("%.2f", getRemainingBudget())
                            + " | Attempted: AED " + String.format("%.2f", amount));
        }
        this.totalExpenses = newTotal;
        this.expenseList.add(new ExpenseItem(description, amount));
    }

    // Subclasses implement their own net balance logic and category label
    public abstract double calculateNetBalance();
    public abstract String getEventCategory();

    // Getters
    public String getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public String getClubName() {
        return clubName;
    }

    public String getEventDate() {
        return eventDate;
    }

    public double getAllocatedBudget() {
        return allocatedBudget;
    }

    public double getTotalExpenses() {
        return totalExpenses;
    }

    public double getRemainingBudget() {
        return allocatedBudget - totalExpenses;
    }

    // Defensive copy protects the internal expense list from outside modification
    public ArrayList<ExpenseItem> getExpenseList() {
        return new ArrayList<>(expenseList);
    }

    @Override
    public boolean isCompliant() {
        return (this.totalExpenses <= this.allocatedBudget) && (this.allocatedBudget <= MAX_CASH_LIMIT);
    }

    @Override
    public String generateAuditSummary() {
        return getAuditHeader() + "\n"
                + "Event: " + eventName + " (" + eventId + ")\n"
                + "Category: " + getEventCategory() + "\n"
                + "Club: " + clubName + " | Date: " + eventDate + "\n"
                + "Allocated Budget: AED " + String.format("%.2f", allocatedBudget) + "\n"
                + "Total Expenses:   AED " + String.format("%.2f", totalExpenses) + "\n"
                + "Remaining Budget: AED " + String.format("%.2f", getRemainingBudget()) + "\n"
                + "Net Balance:      AED " + String.format("%.2f", calculateNetBalance()) + "\n"
                + "Compliance:       " + (isCompliant() ? "PASS" : "FLAG (Exceeds AED " + String.format("%.0f", MAX_CASH_LIMIT) + " limit)");
    }

    @Override
    public int compareTo(CampusEvent other) {
        return this.eventDate.compareTo(other.eventDate);
    }
}