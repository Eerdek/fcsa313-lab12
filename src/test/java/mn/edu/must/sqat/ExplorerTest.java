package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Part C - mini bounded model checker (iterative deepening).
 * Explores EVERY event sequence of length 0..MAX_DEPTH from every initial gumball count
 * and checks invariants I1-I3 on the resulting machine. Depth grows 0, 1, 2, ... so the
 * first violation found is a shortest counterexample. The search never stops early:
 * it always reports the total number of sequences and the number of violating ones.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIAL_GUMBALLS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int event) {
        switch (event) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            case 3 -> m.refill(2);
            default -> throw new IllegalArgumentException("event " + event);
        }
    }

    /** Returns the names of the violated invariants (empty list = all hold). */
    static List<String> violatedInvariants(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) v.add("I1 gumballs >= 0");
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) v.add("I2 SOLD_OUT <=> gumballs == 0");
        if (m.hasCoin() != (m.getState() == State.READY)) v.add("I3 hasCoin <=> READY");
        return v;
    }

    static String describe(int initial, int[] seq, GumballMachine m, List<String> v) {
        StringBuilder s = new StringBuilder("new GumballMachine(" + initial + ")");
        for (int e : seq) s.append(" -> ").append(EVENTS[e]);
        return s + "  ==> state=" + m.getState() + " hasCoin=" + m.hasCoin()
                + " gumballs=" + m.getGumballs() + "  VIOLATES " + v;
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        long total = 0, violating = 0;
        String shortest = null;
        int shortestDepth = -1;
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {        // iterative deepening
            long depthTotal = 0, depthViolating = 0;
            int count = (int) Math.pow(EVENTS.length, depth);     // 4^depth sequences of this length
            for (int initial : INITIAL_GUMBALLS) {
                for (int code = 0; code < count; code++) {
                    int[] seq = new int[depth];                    // code -> base-4 digits = one sequence
                    for (int i = depth - 1, c = code; i >= 0; i--, c /= EVENTS.length) seq[i] = c % EVENTS.length;
                    GumballMachine m = new GumballMachine(initial);
                    for (int e : seq) apply(m, e);
                    depthTotal++;
                    List<String> v = violatedInvariants(m);
                    if (!v.isEmpty()) {
                        depthViolating++;
                        if (shortest == null) {                    // first found = shortest (depth grows)
                            shortest = describe(initial, seq, m, v);
                            shortestDepth = depth;
                        }
                    }
                }
            }
            total += depthTotal;
            violating += depthViolating;
            System.out.printf("depth %d: %4d sequences checked, %4d violating%n", depth, depthTotal, depthViolating);
        }
        System.out.println("TOTAL sequences checked (depth 0.." + MAX_DEPTH + ", initial gumballs 0/1/3): " + total
                + "  (non-empty: " + (total - INITIAL_GUMBALLS.length) + ")");
        System.out.println("TOTAL violating sequences: " + violating);
        System.out.println(shortest == null
                ? "No invariant violation up to depth " + MAX_DEPTH
                : "SHORTEST counterexample (depth " + shortestDepth + "): " + shortest);

        assertEquals(4095, total, "every sequence of length 0.." + MAX_DEPTH + " must be explored");
        assertEquals(0, violating, "invariant violated; shortest counterexample: " + shortest);
    }
}
