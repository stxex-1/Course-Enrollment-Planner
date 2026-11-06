import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class DonTracker {
  private static final String FILENAME = "donations.txt";
  private static final DonationService service = new DonationService();
  private static final Scanner scanner = new Scanner(System.in);

  public static void main(String[] args) {
    System.out.println("======= Donation Tracker System =======");

    try {
      service.loadFromFile(FILENAME);
    } catch (IOException e) {
      System.out.println("Load error: " + e.getMessage());
    }

    boolean mainLoop = true;
    while (mainLoop) {
      System.out.println("\n===== Select your role =====");
      System.out.println("1. Donor ");
      System.out.println("2. Administrator");
      System.out.println("0. Exit system");
      System.out.println("=============================");
      System.out.print("Choose role: ");
      String roleInput = scanner.nextLine().trim();

      switch (roleInput) {
        case "1":
          runDonorMenu();
          break;
        case "2":
          runAdminMenu();
          break;
        case "0":
          mainLoop = false;
          saveDataToFile();
          System.out.println("Exiting system. Goodbye!");
          break;
        default:
          System.out.println("Invalid role choice!");
      }
    }
  }

  private static void runDonorMenu() {
    boolean back = false;
    while (!back) {
      System.out.println("\n--- Donor menu ---");
      System.out.println("1) Submit donation request");
      System.out.println("0) Back to main role menu");
      System.out.print("Choose: ");
      String input = scanner.nextLine().trim();

      if (input.equals("1")) {
        submitDonationRequest();
      } else if (input.equals("0")) {
        back = true;
      } else {
        System.out.println("Invalid choice!");
      }
    }
  }

  private static void runAdminMenu() {
    boolean back = false;
    while (!back) {
      System.out.println("\n--- Administrator menu ---");
      System.out.println("1) Show all registered donations");
      System.out.println("2) Process next priority request");
      System.out.println("3) Process all pending requests");
      System.out.println("4) View queue size");
      System.out.println("5) Search donation by id");
      System.out.println("6) Filter donations by category");
      System.out.println("7) View sorting options");
      System.out.println("8) View campaign summary and analytics");
      System.out.println("9) Add direct donation");
      System.out.println("10) Update donation");
      System.out.println("11) Delete donation");
      System.out.println("12) Save data to file");
      System.out.println("0) Back to main role menu");
      System.out.print("Choose: ");
      String input = scanner.nextLine().trim();

      switch (input) {
        case "1":
          showAllDonations();
          break;
        case "2":
          processNextQueueRequest();
          break;
        case "3":
          processAllQueueRequests();
          break;
        case "4":
          System.out.println("Current pending requests in queue: " + service.getQueueSize());
          break;
        case "5":
          searchDonationById();
          break;
        case "6":
          filterDonationsByType();
          break;
        case "7":
          showSortingSubmenu();
          break;
        case "8":
          showCampaignAnalytics();
          break;
        case "9":
          addDirectDonation();
          break;
        case "10":
          updateDonationInfo();
          break;
        case "11":
          deleteDonationRecord();
          break;
        case "12":
          saveDataToFile();
          break;
        case "0":
          back = true;
          break;
        default:
          System.out.println("Invalid choice!");
      }
    }
  }

  private static void submitDonationRequest() {
    System.out.println("\n--- Submitting donation request ---");
    try {
      System.out.print("Enter type (1 - Cash, 2 - Food): ");
      String typeChoice = scanner.nextLine().trim();

      System.out.print("Enter donation id: ");
      int id = Integer.parseInt(scanner.nextLine().trim());

      System.out.print("Enter donor name: ");
      String name = scanner.nextLine().trim();

      System.out.print("Enter date (DD.MM.YYYY): ");
      String date = scanner.nextLine().trim();

      if (typeChoice.equals("1")) {
        System.out.print("Enter amount: ");
        double amount = Double.parseDouble(scanner.nextLine().trim());

        System.out.print("Enter payment method (Cash/Card): ");
        String method = scanner.nextLine().trim();

        Donation donation = new CashDonation(id, name, amount, date, method);
        service.submitRequest(donation);
      } else if (typeChoice.equals("2")) {
        System.out.print("Enter food type: ");
        String foodType = scanner.nextLine().trim();

        System.out.print("Enter weight (kg): ");
        double weight = Double.parseDouble(scanner.nextLine().trim());

        Donation donation = new FoodDonation(id, name, 0, date, foodType, weight);
        service.submitRequest(donation);
      } else {
        System.out.println("Invalid type selection!");
      }
    } catch (NumberFormatException e) {
      System.out.println("Input error: Numeric values parsed incorrectly!");
    } catch (InvalidDonationException e) {
      System.out.println("Initialization error: " + e.getMessage());
    }
  }

  private static void processNextQueueRequest() {
    System.out.println("\n--- Processing next request ---");
    try {
      service.processNextRequest();
    } catch (EmptyQueueException e) {
      System.out.println("Queue error: " + e.getMessage());
    }
  }

  private static void processAllQueueRequests() {
    System.out.println("\n--- Processing all pending requests ---");
    if (!service.hasPendingRequests()) {
      System.out.println("No pending requests in queue.");
      return;
    }

    while (service.hasPendingRequests()) {
      try {
        service.processNextRequest();
      } catch (EmptyQueueException e) {
        System.out.println("Queue error: " + e.getMessage());
      }
    }
  }

  private static void searchDonationById() {
    System.out.println("\n--- Fast lookup by primary key (id map) ---");
    try {
      System.out.print("Enter id to search: ");
      int id = Integer.parseInt(scanner.nextLine().trim());

      Donation found = service.getById(id);
      System.out.println("Result: id = " + found.getDonationId() + ", Donor = " + found.getDonorName() + ", Amount = " + found.getAmount() + ", Type = " + found.getDonationType());
    } catch (NumberFormatException e) {
      System.out.println("Input error: id must be an integer.");
    } catch (DonationNotFoundException e) {
      System.out.println("Lookup error: " + e.getMessage());
    }
  }

  private static void filterDonationsByType() {
    System.out.println("\n--- Category indexing (Map) ---");
    System.out.print("Enter category type (Cash Donation / Food Donation): ");
    String category = scanner.nextLine().trim();

    List<Donation> list = service.getByType(category);
    System.out.println("Found " + list.size() + " records in category '" + category + "':");
    for (Donation d : list) {
      System.out.println(" - id: " + d.getDonationId() + " | Donor: " + d.getDonorName() + " | Amount: " + d.getAmount());
    }
  }

  private static void showSortingSubmenu() {
    System.out.println("\n--- Sorting options ---");
    System.out.println("1) Natural order (by id)");
    System.out.println("2) Sorted by donor name");
    System.out.println("3) Sorted by amount (descending)");
    System.out.println("4) Multi-criteria sort (type and name)");
    System.out.print("Choose sorting criteria: ");
    String choice = scanner.nextLine().trim();

    System.out.println();
    switch (choice) {
      case "1":
        System.out.println("--- Sorted by natural order (id) ---");
        for (Donation d : service.getSortedByNaturalOrder()) {
          System.out.println(d.getDonationId() + " - " + d.getDonorName());
        }
        break;
      case "2":
        System.out.println("--- Sorted by donor name ---");
        for (Donation d : service.getSortedBy(new DonorNameComparator())) {
          System.out.println(d.getDonorName() + " - " + d.getDonationId());
        }
        break;
      case "3":
        System.out.println("--- Sorted by amount descending ---");
        for (Donation d : service.getSortedBy(new AmountComparator())) {
          System.out.println(d.getAmount() + " - " + d.getDonorName());
        }
        break;
      case "4":
        System.out.println("--- Multi-criteria sort (type and name) ---");
        for (Donation d : service.getSortedBy(new MultiCriteriaComparator())) {
          System.out.println(d.getDonationType() + " - " + d.getDonorName());
        }
        break;
      default:
        System.out.println("Invalid choice!");
    }
  }

  private static void showCampaignAnalytics() {
    System.out.println("\n--- Campaign integration and analytics ---");
    Campaign campaign = new Campaign("Winter Help Campaign");
    for (Donation d : service.getAllDonations()) {
      campaign.addDonation(d);
    }
    campaign.showSummary();
  }

  private static void addDirectDonation() {
    System.out.println("\n--- Direct addition (bypass queue) ---");
    try {
      System.out.print("Enter type (1 - Cash, 2 - Food): ");
      String typeChoice = scanner.nextLine().trim();

      System.out.print("Enter donation id: ");
      int id = Integer.parseInt(scanner.nextLine().trim());

      System.out.print("Enter donor name: ");
      String name = scanner.nextLine().trim();

      System.out.print("Enter date (DD.MM.YYYY): ");
      String date = scanner.nextLine().trim();

      if (typeChoice.equals("1")) {
        System.out.print("Enter amount: ");
        double amount = Double.parseDouble(scanner.nextLine().trim());

        System.out.print("Enter payment method (Cash/Card): ");
        String method = scanner.nextLine().trim();

        Donation donation = new CashDonation(id, name, amount, date, method);
        service.addDonation(donation);
        System.out.println("Direct donation added successfully.");
      } else if (typeChoice.equals("2")) {
        System.out.print("Enter food type: ");
        String foodType = scanner.nextLine().trim();

        System.out.print("Enter weight (kg): ");
        double weight = Double.parseDouble(scanner.nextLine().trim());

        Donation donation = new FoodDonation(id, name, 0, date, foodType, weight);
        service.addDonation(donation);
        System.out.println("Direct donation added successfully.");
      } else {
        System.out.println("Invalid type selection!");
      }
    } catch (NumberFormatException e) {
      System.out.println("Input error: Numeric values parsed incorrectly!");
    } catch (InvalidDonationException e) {
      System.out.println("Addition error: " + e.getMessage());
    }
  }

  private static void updateDonationInfo() {
    System.out.println("\n--- Synchronous CRUD: Update record ---");
    try {
      System.out.print("Enter id of donation to update: ");
      int id = Integer.parseInt(scanner.nextLine().trim());

      System.out.print("Enter new donor name: ");
      String newName = scanner.nextLine().trim();

      System.out.print("Enter new amount: ");
      double newAmount = Double.parseDouble(scanner.nextLine().trim());

      service.updateDonation(id, newAmount, newName);
      System.out.println("Donation record id " + id + " updated successfully.");
    } catch (NumberFormatException e) {
      System.out.println("Input error: Invalid numerical input.");
    } catch (DonationNotFoundException | InvalidDonationException e) {
      System.out.println("Update error: " + e.getMessage());
    }
  }

  private static void deleteDonationRecord() {
    System.out.println("\n--- Synchronous CRUD: Delete record ---");
    try {
      System.out.print("Enter id of donation to remove: ");
      int id = Integer.parseInt(scanner.nextLine().trim());

      System.out.println("Total count before deletion: " + service.getAllDonations().size());
      service.removeDonation(id);
      System.out.println("Donation id " + id + " removed from all registries and indexes.");
      System.out.println("Total count after deletion: " + service.getAllDonations().size());
    } catch (NumberFormatException e) {
      System.out.println("Input error: id must be an integer.");
    } catch (DonationNotFoundException e) {
      System.out.println("Delete error: " + e.getMessage());
    }
  }

  private static void showAllDonations() {
    System.out.println("\n--- All registered donations ---");
    List<Donation> list = service.getAllDonations();
    if (list.isEmpty()) {
      System.out.println("No donations found in storage.");
      return;
    }
    for (Donation d : list) {
      System.out.println("id: " + d.getDonationId() + " | Donor: " + d.getDonorName() + " | Type: " + d.getDonationType() + " | Amount: " + d.getAmount());
    }
  }

  private static void saveDataToFile() {
    System.out.println("\n--- File persistence ---");
    try {
      service.saveToFile(FILENAME);
    } catch (IOException e) {
      System.out.println("Save error: " + e.getMessage());
    }
  }
}