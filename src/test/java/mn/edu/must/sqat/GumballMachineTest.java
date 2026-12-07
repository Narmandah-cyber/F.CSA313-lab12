package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GumballMachineTest {

    @Test
    void initialPositiveInventoryStartsInIdle() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);

        // Act
        GumballMachine.State state = machine.getState();

        // Assert
        assertEquals(GumballMachine.State.IDLE, state);
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void initialZeroInventoryStartsSoldOut() {
        // Arrange
        GumballMachine machine = new GumballMachine(0);

        // Act
        GumballMachine.State state = machine.getState();

        // Assert
        assertEquals(GumballMachine.State.SOLD_OUT, state);
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleInsertCoinAcceptsCoinAndMovesToReady() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);

        // Act
        boolean accepted = machine.insertCoin();

        // Assert
        assertTrue(accepted);
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleEjectCoinIsIgnored() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);

        // Act
        boolean ejected = machine.ejectCoin();

        // Assert
        assertFalse(ejected);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleTurnCrankIsIgnored() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);

        // Act
        boolean dispensed = machine.turnCrank();

        // Assert
        assertFalse(dispensed);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleRefillAddsInventoryAndRemainsIdle() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);

        // Act
        boolean refilled = machine.refill(3);

        // Assert
        assertTrue(refilled);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(5, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyInsertCoinReturnsExtraCoinAndRemainsReady() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        // Act
        boolean extraCoinAccepted = machine.insertCoin();

        // Assert
        assertFalse(extraCoinAccepted);
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyEjectCoinReturnsCoinAndMovesToIdle() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        // Act
        boolean ejected = machine.ejectCoin();

        // Assert
        assertTrue(ejected);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyTurnCrankWithRemainingInventoryDispensesAndMovesToIdle() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        // Act
        boolean dispensed = machine.turnCrank();

        // Assert
        assertTrue(dispensed);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(1, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void readyTurnCrankForLastGumballDispensesAndMovesToSoldOut() {
        // Arrange
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();

        // Act
        boolean dispensed = machine.turnCrank();

        // Assert
        assertTrue(dispensed);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin(), "I3 requires hasCoin to be false outside READY");
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void regressionLastGumballDispenseClearsCoinAndPreservesInvariant() {
        // Arrange
        GumballMachine machine = new GumballMachine(1);

        // Act
        boolean coinAccepted = machine.insertCoin();
        boolean gumballDispensed = machine.turnCrank();

        // Assert
        assertTrue(coinAccepted);
        assertTrue(gumballDispensed);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
        assertFalse(machine.hasCoin(), "I3 requires hasCoin to be false outside READY");
    }

    @Test
    void readyRefillAddsInventoryAndRemainsReady() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        // Act
        boolean refilled = machine.refill(3);

        // Assert
        assertTrue(refilled);
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(5, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutInsertCoinReturnsCoinAndRemainsSoldOut() {
        // Arrange
        GumballMachine machine = new GumballMachine(0);

        // Act
        boolean accepted = machine.insertCoin();

        // Assert
        assertFalse(accepted);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutEjectCoinIsIgnored() {
        // Arrange
        GumballMachine machine = new GumballMachine(0);

        // Act
        boolean ejected = machine.ejectCoin();

        // Assert
        assertFalse(ejected);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutTurnCrankIsIgnored() {
        // Arrange
        GumballMachine machine = new GumballMachine(0);

        // Act
        boolean dispensed = machine.turnCrank();

        // Assert
        assertFalse(dispensed);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutRefillAddsInventoryAndMovesToIdle() {
        // Arrange
        GumballMachine machine = new GumballMachine(0);

        // Act
        boolean refilled = machine.refill(3);

        // Assert
        assertTrue(refilled);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleRefillWithZeroLeavesMachineUnchanged() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);

        // Act
        boolean refilled = machine.refill(0);

        // Assert
        assertFalse(refilled);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyRefillWithNegativeAmountLeavesMachineUnchanged() {
        // Arrange
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        // Act
        boolean refilled = machine.refill(-1);

        // Assert
        assertFalse(refilled);
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }
}
