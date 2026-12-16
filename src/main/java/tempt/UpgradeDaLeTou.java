package tempt;

import java.util.Scanner;

/**
 * Educational console simulator for a 5+2 number draw.
 * No real-money betting, prize claims, or prediction functionality is provided.
 */
public final class UpgradeDaLeTou {
    private final Scanner scanner = new Scanner(System.in);
    private final LotteryService service = new LotteryService();
    private final SessionStatistics statistics = new SessionStatistics();

    public static void main(String[] args) {
        new UpgradeDaLeTou().run();
    }

    private void run() {
        System.out.println("====================================");
        System.out.println("       Java DaLeTou Simulator");
        System.out.println("  Educational simulation - no money");
        System.out.println("====================================");

        boolean running = true;
        while (running) {
            System.out.println("""
                    
                    1. Manually choose a ticket
                    2. Generate a random ticket
                    3. Simulate a draw and compare a ticket
                    4. View session statistics
                    0. Exit
                    """);
            int choice = readInt("Choose: ", 0, 4);
            switch (choice) {
                case 1 -> createManualTicket();
                case 2 -> createRandomTicket();
                case 3 -> simulateAndCompare();
                case 4 -> System.out.println(statistics.summary());
                case 0 -> running = false;
                default -> System.out.println("Unknown option.");
            }
        }
        System.out.println("Thanks for trying the simulator. Goodbye!");
    }

    private void createManualTicket() {
        try {
            int[] front = readNumbers("Enter 5 unique front numbers (1-35), separated by spaces: ", 5, 1, 35);
            int[] back = readNumbers("Enter 2 unique back numbers (1-12), separated by spaces: ", 2, 1, 12);
            LotteryTicket ticket = new LotteryTicket(front, back);
            statistics.recordTicket();
            System.out.println("Ticket created: " + ticket);
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid ticket: " + ex.getMessage());
        }
    }

    private void createRandomTicket() {
        LotteryTicket ticket = service.randomTicket();
        statistics.recordTicket();
        System.out.println("Random ticket: " + ticket);
    }

    private void simulateAndCompare() {
        System.out.println("Create or enter the ticket you want to test.");
        try {
            int[] front = readNumbers("Ticket front numbers (5 unique, 1-35): ", 5, 1, 35);
            int[] back = readNumbers("Ticket back numbers (2 unique, 1-12): ", 2, 1, 12);
            LotteryTicket ticket = new LotteryTicket(front, back);
            statistics.recordTicket();

            LotteryDraw draw = service.draw();
            LotteryService.MatchResult result = service.compare(ticket, draw);
            statistics.recordDraw(result);

            System.out.println("Your ticket: " + ticket);
            System.out.println("Simulated draw: " + draw);
            System.out.printf("Matches: %d front + %d back%n", result.frontMatches(), result.backMatches());
            System.out.println("Reminder: each simulated draw is random and independent; past results do not predict future ones.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid ticket: " + ex.getMessage());
        }
    }

    private int[] readNumbers(String prompt, int count, int min, int max) {
        System.out.println(prompt);
        String[] parts = scanner.nextLine().trim().split("\\s+");
        if (parts.length != count) {
            throw new IllegalArgumentException("Please enter exactly " + count + " numbers.");
        }
        int[] values = new int[count];
        for (int i = 0; i < count; i++) {
            try {
                values[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("All entries must be whole numbers.");
            }
            if (values[i] < min || values[i] > max) {
                throw new IllegalArgumentException("Numbers must be between " + min + " and " + max + ".");
            }
        }
        return values;
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
                // Show the common validation message below.
            }
            System.out.printf("Please enter a number from %d to %d.%n", min, max);
        }
    }
}
