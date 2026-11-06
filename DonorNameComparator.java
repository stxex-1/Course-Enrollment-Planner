import java.util.Comparator;

public class DonorNameComparator implements Comparator<Donation> {
    @Override
    public int compare(Donation d1, Donation d2) {
        return d1.getDonorName().compareToIgnoreCase(d2.getDonorName());
    }
}