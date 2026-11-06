import java.util.Comparator;

public class MultiCriteriaComparator implements Comparator<Donation> {
    @Override
    public int compare(Donation d1, Donation d2) {
        int typeCompare = d1.getDonationType().compareTo(d2.getDonationType());
        if (typeCompare != 0) {
            return typeCompare;
        }
        return d1.getDonorName().compareToIgnoreCase(d2.getDonorName());
    }
}