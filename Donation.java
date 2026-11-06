import java.util.Objects;

public abstract class Donation implements Comparable<Donation> {
    private int donationId;
    private String donorName;
    private double amount;
    private String date;

    public Donation() {
        this.donationId = 0;
        this.donorName = "Unknown";
        this.amount = 0;
        this.date = "00.00.0000";
    }
    public Donation(int donationId, String donorName, double amount, String date) {
        setDonationId(donationId);
        setDonorName(donorName);
        setAmount(amount);
        setDate(date);
    }

    public int getDonationId() {
        return donationId;
    }
    public String getDonorName() {
        return donorName;
    }
    public double getAmount() {
        return amount;
    }
    public String getDate() {
        return date;
    }

    public void setDonationId(int donationId) {
        if (donationId <= 0) {
            throw new InvalidDonationException("Donation id must be positive: " + donationId);
        }
        this.donationId = donationId;
    }
    public void setDonorName(String donorName) {
        if (donorName == null || donorName.trim().isEmpty()) {
            throw new InvalidDonationException("Donor name cannot be empty");
        }
        this.donorName = donorName;
    }
    public void setAmount(double amount) {
        if (amount < 0) {
            throw new InvalidDonationException("Amount cannot be negative: " + amount);
        }
        this.amount = amount;
    }
    public void setDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            throw new InvalidDonationException("Date cannot be empty");
        }
        this.date = date;
    }

    public void displayInfo() {
        System.out.println("Donation id: " + donationId);
        System.out.println("Donor name: " + donorName);
        System.out.println("Amount: " + amount);
        System.out.println("Date: " + date);
    }

    public abstract String getDonationType();
    public abstract double calculateImpact();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Donation donation = (Donation) o;
        return donationId == donation.donationId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(donationId);
    }

    @Override
    public int compareTo(Donation other) {
        return Integer.compare(this.donationId, other.donationId);
    }
}