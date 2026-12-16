package tempt;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SessionStatisticsTest {
    @Test
    void recordsTicketsDrawsAndMatches() {
        SessionStatistics statistics = new SessionStatistics();
        statistics.recordTicket();
        statistics.recordDraw(new LotteryService.MatchResult(3, 1));
        statistics.recordDraw(new LotteryService.MatchResult(5, 2));

        String summary = statistics.summary();
        assertTrue(summary.contains("Tickets created: 1"));
        assertTrue(summary.contains("Draws simulated: 2"));
        assertTrue(summary.contains("Total front-number matches: 8"));
        assertTrue(summary.contains("Total back-number matches: 3"));
        assertTrue(summary.contains("Exact 5+2 matches in simulation: 1"));
    }
}
