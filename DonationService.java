import java.util.*;
import java.io.*;

public class DonationService {
    private final Set<Donation> donationSet = new HashSet<>();
    private final Map<Integer, Donation> idIndex = new HashMap<>();
    private final Map<String, List<Donation>> typeIndex = new HashMap<>();
    private final Queue<Donation> pendingQueue = new ArrayDeque<>();

    public static class DonationRequest implements Comparable<DonationRequest> {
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

    public void submitRequest(Donation donation) {
        if (donation == null) {
            throw new InvalidDonationException("Cannot submit null donation request");
        }
        pendingQueue.offer(donation);
        System.out.println("Request submitted for id: " + donation.getDonationId());
    }

    public boolean hasPendingRequests() {
        return !pendingQueue.isEmpty();
    }

    public int getQueueSize() {
        return pendingQueue.size();
    }

    public void processNextRequest() {
        if (pendingQueue.isEmpty()) {
            throw new EmptyQueueException("No pending donation requests to process");
        }
        Donation donation = pendingQueue.poll();
        try {
            addDonation(donation);
            System.out.println("Processed donation id: " + donation.getDonationId());
        } catch (InvalidDonationException e) {
            System.out.println("Failed to process request: " + e.getMessage());
        }
    }

    public void addDonation(Donation donation) {
        if (donation == null) {
            throw new InvalidDonationException("Cannot add null donation");
        }
        if (idIndex.containsKey(donation.getDonationId())) {
            throw new InvalidDonationException("Duplicate donation id: " + donation.getDonationId());
        }

        donationSet.add(donation);
        idIndex.put(donation.getDonationId(), donation);

        List<Donation> list = typeIndex.get(donation.getDonationType());
        if (list == null) {
            list = new ArrayList<>();
            typeIndex.put(donation.getDonationType(), list);
        }
        list.add(donation);
    }

    public void updateDonation(int id, double newAmount, String newDonorName) throws DonationNotFoundException {
        Donation donation = getById(id);
        if (newAmount < 0) {
            throw new InvalidDonationException("Amount cannot be negative: " + newAmount);
        }
        if (newDonorName == null || newDonorName.trim().isEmpty()) {
            throw new InvalidDonationException("Donor name cannot be empty");
        }

        donation.setAmount(newAmount);
        donation.setDonorName(newDonorName);
    }

    public Donation getById(int id) throws DonationNotFoundException {
        Donation donation = idIndex.get(id);
        if (donation == null) {
            throw new DonationNotFoundException("Donation with id " + id + " not found");
        }
        return donation;
    }

    public List<Donation> getByType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<Donation> list = typeIndex.get(type);
        if (list == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(list);
    }

    public List<Donation> getAllDonations() {
        return new ArrayList<>(donationSet);
    }

    public void removeDonation(int id) throws DonationNotFoundException {
        Donation donation = idIndex.remove(id);
        if (donation == null) {
            throw new DonationNotFoundException("Cannot remove: Donation with id " + id + " not found");
        }

        donationSet.remove(donation);

        List<Donation> list = typeIndex.get(donation.getDonationType());
        if (list != null) {
            list.remove(donation);
            if (list.isEmpty()) {
                typeIndex.remove(donation.getDonationType());
            }
        }
    }

    public List<Donation> getSortedByNaturalOrder() {
        List<Donation> list = getAllDonations();
        Collections.sort(list);
        return list;
    }

    public List<Donation> getSortedBy(Comparator<Donation> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        List<Donation> list = getAllDonations();
        list.sort(comparator);
        return list;
    }

    public void saveToFile(String filename) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Donation d : donationSet) {
                if (d instanceof CashDonation) {
                    CashDonation cd = (CashDonation) d;
                    writer.write("CASH;" + cd.getDonationId() + ";" + cd.getDonorName() + ";"
                            + cd.getAmount() + ";" + cd.getDate() + ";" + cd.getPaymentMethod());
                } else if (d instanceof FoodDonation) {
                    FoodDonation fd = (FoodDonation) d;
                    writer.write("FOOD;" + fd.getDonationId() + ";" + fd.getDonorName() + ";"
                            + fd.getAmount() + ";" + fd.getDate() + ";" + fd.getFoodType() + ";" + fd.getWeight());
                }
                writer.newLine();
            }
            System.out.println("Data saved to file successfully: " + filename);
        }
    }

    public void loadFromFile(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";");
                String type = parts[0];
                int id = Integer.parseInt(parts[1]);
                String donor = parts[2];
                double amount = Double.parseDouble(parts[3]);
                String date = parts[4];

                if (type.equals("Cach")) {
                    String method = parts[5];
                    addDonation(new CashDonation(id, donor, amount, date, method));
                } else if (type.equals("Food")) {
                    String foodType = parts[5];
                    double weight = Double.parseDouble(parts[6]);
                    addDonation(new FoodDonation(id, donor, amount, date, foodType, weight));
                }
            }
            System.out.println("Data loaded from file successfully: " + filename);
        }

    }
}