package tempt;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LotteryServiceTest {
    private final LotteryService service = new LotteryService();

    @Test
    void randomTicketAlwaysContainsValidUniqueNumbers() {
        for (int i = 0; i < 500; i++) {
            LotteryTicket ticket = service.randomTicket();
            assertEquals(5, ticket.front().length);
            assertEquals(2, ticket.back().length);
            assertTrue(java.util.Arrays.stream(ticket.front()).allMatch(n -> n >= 1 && n <= 35));
            assertTrue(java.util.Arrays.stream(ticket.back()).allMatch(n -> n >= 1 && n <= 12));
            assertEquals(5, java.util.Arrays.stream(ticket.front()).distinct().count());
            assertEquals(2, java.util.Arrays.stream(ticket.back()).distinct().count());
        }
    }

    @Test
    void comparesTicketAgainstKnownDraw() {
        LotteryTicket chosen = new LotteryTicket(
                new int[]{1, 2, 3, 4, 5}, new int[]{1, 2});
        LotteryTicket result = new LotteryTicket(
                new int[]{3, 4, 5, 6, 7}, new int[]{2, 9});

        LotteryService.MatchResult matches =
                service.compare(chosen, new LotteryDraw(result));

        assertEquals(3, matches.frontMatches());
        assertEquals(1, matches.backMatches());
    }

    @Test
    void rejectsNullInputs() {
        LotteryDraw draw = service.draw();
        assertThrows(IllegalArgumentException.class, () -> service.compare(null, draw));
        LotteryTicket ticket = service.randomTicket();
        assertThrows(IllegalArgumentException.class, () -> service.compare(ticket, null));
    }
}
