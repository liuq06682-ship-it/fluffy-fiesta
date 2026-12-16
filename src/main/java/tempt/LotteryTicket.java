package tempt;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Immutable ticket: five unique front numbers and two unique back numbers. */
public final class LotteryTicket {
    private final int[] front;
    private final int[] back;

    public LotteryTicket(int[] front, int[] back) {
        validateNumbers(front, 5, 1, 35, "front");
        validateNumbers(back, 2, 1, 12, "back");
        this.front = sortedCopy(front);
        this.back = sortedCopy(back);
    }

    private static void validateNumbers(int[] values, int expected, int min, int max, String label) {
        if (values == null || values.length != expected) {
            throw new IllegalArgumentException(label + " numbers must contain exactly " + expected + " values.");
        }
        Set<Integer> seen = new HashSet<>();
        for (int value : values) {
            if (value < min || value > max) {
                throw new IllegalArgumentException(label + " numbers must be between " + min + " and " + max + ".");
            }
            if (!seen.add(value)) {
                throw new IllegalArgumentException(label + " numbers must be unique.");
            }
        }
    }

    private static int[] sortedCopy(int[] values) {
        int[] copy = Arrays.copyOf(values, values.length);
        Arrays.sort(copy);
        return copy;
    }

    public int[] front() { return Arrays.copyOf(front, front.length); }
    public int[] back() { return Arrays.copyOf(back, back.length); }

    public int frontMatches(LotteryTicket other) {
        return intersectionCount(front, other.front);
    }

    public int backMatches(LotteryTicket other) {
        return intersectionCount(back, other.back);
    }

    private static int intersectionCount(int[] a, int[] b) {
        int count = 0;
        for (int value : a) {
            if (Arrays.binarySearch(b, value) >= 0) count++;
        }
        return count;
    }

    @Override
    public String toString() {
        return "Front " + Arrays.toString(front) + " | Back " + Arrays.toString(back);
    }
}
