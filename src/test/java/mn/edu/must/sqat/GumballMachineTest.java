package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Part B - transition coverage: ONE test per FSM transition (README transition table).
 * Each test: short setup to reach the source state + the event + asserts on
 * target state, return value, gumballs and dispensed.
 */
class GumballMachineTest {

    /** Machine in READY with the given number of gumballs. */
    private static GumballMachine ready(int gumballs) {
        GumballMachine m = new GumballMachine(gumballs);
        assertTrue(m.insertCoin());
        return m;
    }

    // ---------- initial transitions ----------

    @Test
    void t00a_newPositive_startsIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t00b_newZero_startsSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t00c_newNegative_throws() {
        assertThrows(IllegalArgumentException.class, () -> new GumballMachine(-1));
    }

    // ---------- IDLE (4) ----------

    @Test
    void t01_idle_insertCoin_goesToReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t04_idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- READY (5) ----------

    @Test
    void t05_ready_insertCoin_ignored() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t06_ready_ejectCoin_goesToIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t07_ready_turnCrank_moreThanOneLeft_goesToIdle() {
        GumballMachine m = ready(3);                 // guard [gumballs > 1]
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t08_ready_turnCrank_lastOne_goesToSoldOut() {
        GumballMachine m = ready(1);                 // guard [gumballs == 1]
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void t09_ready_refill_staysReady() {
        GumballMachine m = ready(1);
        assertTrue(m.refill(2));
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- SOLD_OUT (4) ----------

    @Test
    void t10_soldOut_insertCoin_rejected() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t13_soldOut_refill_goesToIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- any state + refill(n <= 0): no change, false ----------

    @Test
    void t14_anyState_refillNonPositive_noChange() {
        GumballMachine idle = new GumballMachine(3);
        assertFalse(idle.refill(0));
        assertEquals(State.IDLE, idle.getState());
        assertEquals(3, idle.getGumballs());

        GumballMachine ready = ready(3);
        assertFalse(ready.refill(-1));
        assertEquals(State.READY, ready.getState());
        assertEquals(3, ready.getGumballs());

        GumballMachine soldOut = new GumballMachine(0);
        assertFalse(soldOut.refill(0));
        assertEquals(State.SOLD_OUT, soldOut.getState());
        assertEquals(0, soldOut.getGumballs());
    }

    // ---------- Part D1: regression test from the checker's shortest counterexample ----------
    // ExplorerTest (results/checker-bug.txt): new GumballMachine(1) -> insertCoin -> turnCrank
    // ends in SOLD_OUT with hasCoin=true, violating I3 (hasCoin <=> state == READY).

    @Test
    void regression_lastGumballSold_coinIsConsumed_I3() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin(), "I3: hasCoin must be false when state is SOLD_OUT");
    }
}
