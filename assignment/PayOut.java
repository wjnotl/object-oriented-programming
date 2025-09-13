package assignment;

public class PayOut extends Transaction {
    public PayOut(double amount, TransactionAccount destinationAccount) {
        super(amount, null, destinationAccount);
    }

    // methods
    public String process() {
        if (super.getStatus().equals("Processing")) {
            return "Transaction already processing!";
        }

        if (super.getProcessedAt() != null) {
            return "Transaction already processed!";
        }

        super.setProcessing();

        if (!(super.getDestinationAccount() instanceof CustomWallet)) {
            super.setFailed();
            return "Payout not supported!";
        }

        String error = super.getDestinationAccount().deposit(super.getAmount());
        if (error != null) {
            super.setFailed();
            return error;
        }

        super.setCompleted();
        return null;
    }
}
