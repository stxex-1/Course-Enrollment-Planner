import java.util.Comparator;

public class AmountComparator implements Comparator<Donation> {
    @Override
    public int compare(Donation d1, Donation d2) {
        return Double.compare(d2.getAmount(), d1.getAmount());
    }
}