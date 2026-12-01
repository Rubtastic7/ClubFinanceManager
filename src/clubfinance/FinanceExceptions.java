package clubfinance;

// Custom Checked Exception 1: Blocks spending beyond the allocated event budget
class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

// Custom Checked Exception 2: Blocks negative numbers or blank text inputs
class InvalidTransactionException extends Exception {
    public InvalidTransactionException(String message) {
        super(message);
    }
}