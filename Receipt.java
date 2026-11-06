public class Receipt {
    private int donationId;
    private String donorName;
    private double amount;
    private String paymentMethod;

    public Receipt(int donationId, String donorName, double amount, String paymentMethod) {
        this.donationId = donationId;
        this.donorName = donorName;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    public void print() {
        System.out.println("Receipt #" + donationId + " for " + donorName + " - " + amount + " paid by " + paymentMethod);
    }
}