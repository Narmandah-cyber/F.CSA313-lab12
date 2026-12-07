package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private enum Event {
        INSERT_COIN, EJECT_COIN, TURN_CRANK, REFILL_TWO;

        void apply(GumballMachine machine) {
            switch (this) {
                case INSERT_COIN -> machine.insertCoin();
                case EJECT_COIN -> machine.ejectCoin();
                case TURN_CRANK -> machine.turnCrank();
                case REFILL_TWO -> machine.refill(2);
            }
        }

        @Override
        public String toString() {
            return switch (this) {
                case INSERT_COIN -> "insertCoin()";
                case EJECT_COIN -> "ejectCoin()";
                case TURN_CRANK -> "turnCrank()";
                case REFILL_TWO -> "refill(2)";
            };
        }
    }

    private static final class Summary {
        int explored;
        int violating;
        Counterexample shortest;
    }

    private record Counterexample(int initialInventory, List<Event> events, List<String> invariants) { }

    @Test
    void boundedExplorationFindsInvariantViolations() {
        // Arrange
        int[] initialInventories = {0, 1, 3};
        Summary summary = new Summary();

        // Act: iterative deepening visits every sequence length from 0 through 5.
        for (int depth = 0; depth <= 5; depth++) {
            for (int initialInventory : initialInventories) {
                explore(depth, initialInventory, new ArrayList<>(), summary);
            }
        }

        // Assert and report the complete exploration, including its shortest counterexample.
        System.out.printf("Total explored sequences: %d%n", summary.explored);
        System.out.printf("Violating sequences: %d%n", summary.violating);
        if (summary.shortest == null) {
            System.out.println("Shortest counterexample initial inventory: none");
            System.out.println("Shortest counterexample event sequence: none");
            System.out.println("Violated invariants: none");
        } else {
            System.out.printf("Shortest counterexample initial inventory: %d%n", summary.shortest.initialInventory());
            System.out.printf("Shortest counterexample event sequence: %s%n", format(summary.shortest.events()));
            System.out.printf("Violated invariants: %s%n", String.join(", ", summary.shortest.invariants()));
        }
        assertEquals(4095, summary.explored, "must explore all event sequences through depth 5");
        assertEquals(0, summary.violating, "invariant violations were found; see the shortest counterexample above");
    }

    private static void explore(int remaining, int initialInventory, List<Event> events, Summary summary) {
        if (remaining == 0) {
            summary.explored++;
            GumballMachine machine = new GumballMachine(initialInventory);
            for (Event event : events) event.apply(machine);
            List<String> violated = findViolations(machine);
            if (!violated.isEmpty()) {
                summary.violating++;
                if (summary.shortest == null) {
                    summary.shortest = new Counterexample(initialInventory, List.copyOf(events), violated);
                }
            }
            return;
        }
        for (Event event : Event.values()) {
            events.add(event);
            explore(remaining - 1, initialInventory, events, summary);
            events.remove(events.size() - 1);
        }
    }

    private static List<String> findViolations(GumballMachine machine) {
        List<String> violated = new ArrayList<>();
        if (machine.getGumballs() < 0) violated.add("I1");
        if ((machine.getState() == GumballMachine.State.SOLD_OUT) != (machine.getGumballs() == 0)) violated.add("I2");
        if (machine.hasCoin() != (machine.getState() == GumballMachine.State.READY)) violated.add("I3");
        return violated;
    }

    private static String format(List<Event> events) {
        return "[" + String.join(", ", events.stream().map(Event::toString).toList()) + "]";
    }
}
