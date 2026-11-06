public class ReportPrinter {
    public void printReport(Donation donation) {
        System.out.println("Report: " + donation.getDonorName() + " | " + donation.getDonationType() + " | impact " + donation.calculateImpact());
    }
}