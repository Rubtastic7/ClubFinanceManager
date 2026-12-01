package clubfinance;

// Large campus fest funded by club budget + external sponsorship
class FlagshipFest extends CampusEvent {
    private double sponsorshipAmount;

    public FlagshipFest(String eventId, String eventName, String clubName, String eventDate,
            double allocatedBudget, double sponsorshipAmount) throws InvalidTransactionException {
        super(eventId, eventName, clubName, eventDate, allocatedBudget);
        if (!Double.isFinite(sponsorshipAmount) || sponsorshipAmount < 0) {
            throw new InvalidTransactionException("Sponsorship amount must be a valid, non-negative amount!");
        }
        this.sponsorshipAmount = sponsorshipAmount;
    }

    public double getSponsorshipAmount() {
        return sponsorshipAmount;
    }

    @Override
    public String getEventCategory() {
        return "Flagship Fest";
    }

    @Override
    public double calculateNetBalance() {
        return (getAllocatedBudget() + sponsorshipAmount) - getTotalExpenses();
    }

    @Override
    public String generateAuditSummary() {
        return super.generateAuditSummary() + "\nSponsorship Secured: AED " + String.format("%.2f", sponsorshipAmount);
    }
}

// Standard club workshop tracking expected student turnout
class ClubWorkshop extends CampusEvent {
    private int expectedAttendees;

    public ClubWorkshop(String eventId, String eventName, String clubName, String eventDate,
            double allocatedBudget, int expectedAttendees) throws InvalidTransactionException {
        super(eventId, eventName, clubName, eventDate, allocatedBudget);
        if (expectedAttendees < 0) {
            throw new InvalidTransactionException("Expected attendees cannot be negative!");
        }
        this.expectedAttendees = expectedAttendees;
    }

    public int getExpectedAttendees() {
        return expectedAttendees;
    }

    @Override
    public String getEventCategory() {
        return "Club Workshop";
    }

    @Override
    public double calculateNetBalance() {
        return getRemainingBudget();
    }

    @Override
    public String generateAuditSummary() {
        return super.generateAuditSummary() + "\nExpected Attendees: " + expectedAttendees;
    }
}

// Charity event tracking donations raised
class CharityFundraiser extends CampusEvent {
    private double donationsCollected;

    public CharityFundraiser(String eventId, String eventName, String clubName, String eventDate,
            double allocatedBudget, double donationsCollected) throws InvalidTransactionException {
        super(eventId, eventName, clubName, eventDate, allocatedBudget);
        if (!Double.isFinite(donationsCollected) || donationsCollected < 0) {
            throw new InvalidTransactionException("Donations collected must be a valid, non-negative amount!");
        }
        this.donationsCollected = donationsCollected;
    }

    public double getDonationsCollected() {
        return donationsCollected;
    }

    @Override
    public String getEventCategory() {
        return "Charity Fundraiser";
    }

    @Override
    public double calculateNetBalance() {
        return (getAllocatedBudget() + donationsCollected) - getTotalExpenses();
    }

    @Override
    public String generateAuditSummary() {
        return super.generateAuditSummary() + "\nDonations Raised: AED " + String.format("%.2f", donationsCollected);
    }
}