package assignment;

public class TopUp extends Transaction {
    public TopUp(double amount, TransactionAccount sourceAccount, TransactionAccount destinationAccount) {
        super(amount, sourceAccount, destinationAccount);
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

        if (super.getSourceAccount() instanceof CustomWallet) {
            super.setFailed();
            return "Top up not supported!";
        }

        if (!(super.getDestinationAccount() instanceof CustomWallet)) {
            super.setFailed();
            return "Top up not supported!";
        }

        Object systemBank = Bank.getBank("Maybank", "0123456789012345", "123456");
        if (systemBank == null) {
            super.setFailed();
            return "System bank not found!";
        } else if (systemBank instanceof String) {
            super.setFailed();
            return "System Bank " + (String) systemBank;
        }

        String error = super.getSourceAccount().charge(super.getAmount());
        if (error != null) {
            super.setFailed();
            return error;
        }

        error = ((Bank) systemBank).deposit(super.getAmount());
        if (error != null) {
            super.getSourceAccount().deposit(super.getAmount());
            super.setFailed();
            return "System Bank " + error;
        }

        error = super.getDestinationAccount().deposit(super.getAmount());
        if (error != null) {
            ((Bank) systemBank).charge(super.getAmount());
            super.getSourceAccount().deposit(super.getAmount());
            super.setFailed();
            return error;
        }

        super.setCompleted();
        return null;
    }
}
