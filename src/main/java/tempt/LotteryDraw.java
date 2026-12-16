package tempt;

/** A draw result represented using the same validated structure as a ticket. */
public final class LotteryDraw {
    private final LotteryTicket result;

    public LotteryDraw(LotteryTicket result) {
        if (result == null) throw new IllegalArgumentException("Draw result cannot be null.");
        this.result = result;
    }

    public LotteryTicket asTicket() {
        return result;
    }

    @Override
    public String toString() {
        return result.toString();
    }
}
