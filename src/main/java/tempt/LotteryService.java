package tempt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Generates independent random tickets and simulated draw results. */
public final class LotteryService {
    public LotteryTicket randomTicket() {
        return new LotteryTicket(randomUniqueNumbers(1, 35, 5), randomUniqueNumbers(1, 12, 2));
    }

    public LotteryDraw draw() {
        return new LotteryDraw(randomTicket());
    }

    private int[] randomUniqueNumbers(int min, int max, int count) {
        List<Integer> values = new ArrayList<>();
        for (int n = min; n <= max; n++) values.add(n);
        Collections.shuffle(values);
        int[] result = new int[count];
        for (int i = 0; i < count; i++) result[i] = values.get(i);
        return result;
    }

    public MatchResult compare(LotteryTicket ticket, LotteryDraw draw) {
        if (ticket == null || draw == null) throw new IllegalArgumentException("Ticket and draw are required.");
        LotteryTicket result = draw.asTicket();
        return new MatchResult(ticket.frontMatches(result), ticket.backMatches(result));
    }

    public record MatchResult(int frontMatches, int backMatches) { }
}
