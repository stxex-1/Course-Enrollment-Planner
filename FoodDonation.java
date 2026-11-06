public class FoodDonation extends Donation implements Measurable {
    private String foodType;
    private double weight;

    public FoodDonation(int donationId, String donorName, double amount, String date, String foodType, double weight) {
        super(donationId, donorName, amount, date);
        this.foodType = foodType;
        this.weight = weight;
    }

    public String getFoodType() {
        return foodType;
    }
    @Override
    public double getWeight() {
        return weight;
    }

    public void setFoodType(String foodType) {
        if (foodType == null || foodType.trim().isEmpty()) {
            throw new InvalidDonationException("Food type cannot be empty");
        }
        this.foodType = foodType;
    }

    public void setWeight(double weight) {
        if (weight <= 0) {
            throw new InvalidDonationException("Weight must be positive: " + weight);
        }
        this.weight = weight;
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Food Type: " + foodType);
        System.out.println("Weight: " + weight + " kg");
    }

    @Override
    public String getDonationType() {
        return "Food Donation";
    }

    @Override
    public double calculateImpact() {
        return weight * 5;
    }

    public void printFoodDetails() {
        System.out.println("Food donation: " + foodType + ", " + weight + " kg");
    }

    @Override
    public boolean isHeavy() {
        return weight >= 10;
    }
}