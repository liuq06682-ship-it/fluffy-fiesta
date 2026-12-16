package lumen.hive;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lumen Hive: a local, educational distributed-compute simulator.
 *
 * It simulates worker nodes and task routing on one JVM. It does NOT discover
 * GPUs, use remote machines, access private files, or connect to a real model.
 */
public final class LumenHiveSimulator {
    enum DataClass { PUBLIC, REDACTED, PRIVATE }

    record Task(String id, String description, int workUnits, DataClass dataClass) {
        Task {
            Objects.requireNonNull(id);
            Objects.requireNonNull(description);
            Objects.requireNonNull(dataClass);
            if (workUnits < 1) throw new IllegalArgumentException("workUnits must be >= 1");
        }
    }

    static final class WorkerNode {
        final String id;
        final double capacity;
        final int maxDataLevel; // PUBLIC=0, REDACTED=1, PRIVATE=2
        final ExecutorService executor;
        volatile boolean online = true;
        final AtomicInteger active = new AtomicInteger();
        final AtomicInteger completed = new AtomicInteger();

        WorkerNode(String id, double capacity, int maxDataLevel, int threads) {
            if (capacity <= 0 || threads < 1) throw new IllegalArgumentException("Invalid node capacity");
            this.id = id;
            this.capacity = capacity;
            this.maxDataLevel = maxDataLevel;
            this.executor = Executors.newFixedThreadPool(threads, r -> {
                Thread t = new Thread(r, "hive-" + id);
                t.setDaemon(true);
                return t;
            });
        }

        boolean canRun(Task task) {
            return online && dataLevel(task.dataClass()) <= maxDataLevel;
        }

        Future<String> submit(Task task) {
            return executor.submit(() -> {
                if (!online) throw new IllegalStateException("Node went offline before execution");
                active.incrementAndGet();
                try {
                    long millis = Math.max(10L, Math.min(800L, Math.round(task.workUnits() * 100.0 / capacity)));
                    Thread.sleep(millis); // simulated compute, not real GPU work
                    if (!online) throw new IllegalStateException("Node went offline during execution");
                    completed.incrementAndGet();
                    return "completed in simulated " + millis + " ms";
                } finally {
                    active.decrementAndGet();
                }
            });
        }

        void close() { executor.shutdownNow(); }
    }

    static int dataLevel(DataClass value) {
        return switch (value) {
            case PUBLIC -> 0;
            case REDACTED -> 1;
            case PRIVATE -> 2;
        };
    }

    static final class HiveScheduler {
        private final List<WorkerNode> nodes;
        private final int maxAttempts;

        HiveScheduler(List<WorkerNode> nodes, int maxAttempts) {
            this.nodes = new ArrayList<>(nodes);
            this.maxAttempts = Math.max(1, maxAttempts);
        }

        String run(Task task) {
            Set<String> attempted = new HashSet<>();
            List<String> failures = new ArrayList<>();
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                WorkerNode node = choose(task, attempted);
                if (node == null) {
                    return "REJECTED " + task.id() + ": no authorized online node for " + task.dataClass();
                }
                attempted.add(node.id);
                try {
                    String result = node.submit(task).get(2, TimeUnit.SECONDS);
                    return "OK " + task.id() + " -> " + node.id + " (" + result + ", attempt " + attempt + ")";
                } catch (Exception ex) {
                    failures.add(node.id + ": " + rootMessage(ex));
                    node.online = false; // fail closed; operator may explicitly bring it back
                }
            }
            return "FAILED " + task.id() + ": " + String.join("; ", failures);
        }

        private WorkerNode choose(Task task, Set<String> attempted) {
            return nodes.stream()
                    .filter(n -> !attempted.contains(n.id) && n.canRun(task))
                    .min(Comparator.comparingDouble(n -> (n.active.get() + 1.0) / n.capacity))
                    .orElse(null);
        }

        List<WorkerNode> nodes() { return Collections.unmodifiableList(nodes); }
    }

    private static String rootMessage(Throwable ex) {
        Throwable current = ex;
        while (current.getCause() != null) current = current.getCause();
        return current.getMessage() == null ? current.getClass().getSimpleName() : current.getMessage();
    }

    private static void printStatus(HiveScheduler scheduler) {
        System.out.println("\n--- HIVE NODE STATUS ---");
        for (WorkerNode n : scheduler.nodes()) {
            System.out.printf(Locale.ROOT, "%-12s %-7s capacity=%4.1f active=%d completed=%d dataLevel=%d%n",
                    n.id, n.online ? "ONLINE" : "OFFLINE", n.capacity,
                    n.active.get(), n.completed.get(), n.maxDataLevel);
        }
    }

    public static void main(String[] args) {
        List<WorkerNode> nodes = List.of(
                new WorkerNode("node-alpha", 1.0, 0, 1), // public tasks only
                new WorkerNode("node-beta", 2.0, 1, 1),  // public + redacted
                new WorkerNode("node-local", 3.0, 2, 1)  // private tasks, local trusted node
        );
        HiveScheduler scheduler = new HiveScheduler(nodes, 3);
        try {
            System.out.println("LUMEN HIVE · LOCAL SIMULATOR");
            System.out.println("All nodes run inside this one Java process; no remote GPU is connected.");
            printStatus(scheduler);

            List<Task> tasks = List.of(
                    new Task("T-001", "Public benchmark", 3, DataClass.PUBLIC),
                    new Task("T-002", "Redacted text analysis", 5, DataClass.REDACTED),
                    new Task("T-003", "Private memory operation", 4, DataClass.PRIVATE),
                    new Task("T-004", "Another public benchmark", 2, DataClass.PUBLIC)
            );

            System.out.println("\n--- FIRST TASK BATCH ---");
            for (Task task : tasks) System.out.println(scheduler.run(task));

            System.out.println("\n--- SIMULATE NODE FAILURE ---");
            nodes.get(1).online = false;
            System.out.println("node-beta set OFFLINE by simulator.");
            System.out.println(scheduler.run(new Task("T-005", "Public task after node loss", 4, DataClass.PUBLIC)));
            System.out.println(scheduler.run(new Task("T-006", "Redacted task after node loss", 4, DataClass.REDACTED)));
            System.out.println(scheduler.run(new Task("T-007", "Private task remains local-only", 4, DataClass.PRIVATE)));

            printStatus(scheduler);
            System.out.println("\nDemo finished. No personal data or external compute was used.");
        } finally {
            nodes.forEach(WorkerNode::close);
        }
    }
}
