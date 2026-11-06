public class CashDonation extends Donation implements Receiptable {
    private String paymentMethod;
    private final Receipt receipt;

    public CashDonation(int donationId, String donorName, double amount, String date, String paymentMethod) {
        super(donationId, donorName, amount, date);
        setPaymentMethod(paymentMethod);
        this.receipt = new Receipt(donationId, donorName, amount, paymentMethod);
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }
    public void setPaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new InvalidDonationException("Payment method cannot be empty");
        }
        this.paymentMethod = paymentMethod;
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Payment method: " + paymentMethod);
    }

    @Override
    public String getDonationType() {
        return "Cash Donation";
    }

    @Override
    public double calculateImpact() {
        return getAmount() / 200;
    }

    @Override
    public void printReceipt() {
        receipt.print();
    }

    @Override
    public boolean isCardPayment() {
        return paymentMethod.equalsIgnoreCase("Card");
    }
}