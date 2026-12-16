package tempt;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LotteryTicketTest {
    @Test
    void acceptsValidTicketAndSortsNumbers() {
        LotteryTicket ticket = new LotteryTicket(
                new int[]{9, 1, 30, 12, 5},
                new int[]{8, 2});

        assertArrayEquals(new int[]{1, 5, 9, 12, 30}, ticket.front());
        assertArrayEquals(new int[]{2, 8}, ticket.back());
    }

    @Test
    void rejectsWrongNumberCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new LotteryTicket(new int[]{1, 2, 3, 4}, new int[]{1, 2}));
    }

    @Test
    void rejectsOutOfRangeAndDuplicateNumbers() {
        assertThrows(IllegalArgumentException.class,
                () -> new LotteryTicket(new int[]{1, 2, 3, 4, 36}, new int[]{1, 2}));
        assertThrows(IllegalArgumentException.class,
                () -> new LotteryTicket(new int[]{1, 2, 3, 4, 4}, new int[]{1, 2}));
        assertThrows(IllegalArgumentException.class,
                () -> new LotteryTicket(new int[]{1, 2, 3, 4, 5}, new int[]{1, 13}));
    }

    @Test
    void countsFrontAndBackMatches() {
        LotteryTicket first = new LotteryTicket(
                new int[]{1, 2, 3, 4, 5}, new int[]{6, 7});
        LotteryTicket second = new LotteryTicket(
                new int[]{3, 4, 5, 6, 7}, new int[]{1, 7});

        assertEquals(3, first.frontMatches(second));
        assertEquals(1, first.backMatches(second));
    }

    @Test
    void returnedArraysCannotMutateTicket() {
        LotteryTicket ticket = new LotteryTicket(
                new int[]{1, 2, 3, 4, 5}, new int[]{1, 2});
        int[] numbers = ticket.front();
        numbers[0] = 35;

        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, ticket.front());
    }
}
