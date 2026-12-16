package tempt;

/** In-memory statistics for the current application session. */
public final class SessionStatistics {
    private int ticketsCreated;
    private int drawsRun;
    private int frontMatches;
    private int backMatches;
    private int exactFrontAndBack;

    public void recordTicket() { ticketsCreated++; }

    public void recordDraw(LotteryService.MatchResult result) {
        drawsRun++;
        frontMatches += result.frontMatches();
        backMatches += result.backMatches();
        if (result.frontMatches() == 5 && result.backMatches() == 2) exactFrontAndBack++;
    }

    public String summary() {
        return """
                Session statistics
                Tickets created: %d
                Draws simulated: %d
                Total front-number matches: %d
                Total back-number matches: %d
                Exact 5+2 matches in simulation: %d
                """.formatted(ticketsCreated, drawsRun, frontMatches, backMatches, exactFrontAndBack);
    }
}
