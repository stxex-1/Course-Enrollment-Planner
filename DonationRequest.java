public class DonationRequest implements Comparable<DonationRequest> {
    private final Donation donation;
    private final int priority;

    public DonationRequest(Donation donation) {
        this.donation = donation;
        if (donation instanceof FoodDonation) {
            this.priority = 1;
        } else {
            this.priority = 2;
        }
    }

    public Donation getDonation() {
        return donation;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public int compareTo(DonationRequest other) {
        return Integer.compare(this.priority, other.priority);
    }
}