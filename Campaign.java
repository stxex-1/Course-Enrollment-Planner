import java.util.*;

public class Campaign {
    private String name;
    private List<Donation> donations;

    public Campaign(String name) {
        this.name = name;
        this.donations = new ArrayList<>();
    }

    public void addDonation(Donation donation) {
        donations.add(donation);
    }

    public double getTotalAmount() {
        double total = 0;
        for (Donation d : donations) {
            total += d.getAmount();
        }
        return total;
    }

    public double getTotalImpact() {
        double total = 0;
        for (Donation d : donations) {
            total += d.calculateImpact();
        }
        return total;
    }

    public void showSummary() {
        System.out.println("Campaign: " + name);
        System.out.println("Donations count: " + donations.size());
        System.out.println("Total amount: " + getTotalAmount());
        System.out.println("Total impact: " + getTotalImpact());
    }
}