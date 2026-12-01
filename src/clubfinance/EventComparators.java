package clubfinance;

import java.util.Comparator;

// Comparator 1: Sorts events from HIGHEST allocated budget to LOWEST
class BudgetComparator implements Comparator<CampusEvent> {
    @Override
    public int compare(CampusEvent e1, CampusEvent e2) {
        return Double.compare(e2.getAllocatedBudget(), e1.getAllocatedBudget());
    }
}

// Comparator 2: Sorts events from HIGHEST remaining funds to LOWEST
class RemainingFundsComparator implements Comparator<CampusEvent> {
    @Override
    public int compare(CampusEvent e1, CampusEvent e2) {
        return Double.compare(e2.getRemainingBudget(), e1.getRemainingBudget());
    }
}