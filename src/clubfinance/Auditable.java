package clubfinance;

public interface Auditable {
    // Review threshold (AED 5,000): budgets above this are flagged
    double MAX_CASH_LIMIT = 5000.0;

    String generateAuditSummary();
    boolean isCompliant();

    default String getAuditHeader() {
        return "=== BITS DUBAI CAMPUS CLUB FINANCIAL AUDIT ===";
    }
}