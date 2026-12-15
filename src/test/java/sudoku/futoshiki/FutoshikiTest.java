package sudoku.futoshiki;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sudoku.Cell;
import sudoku.Point;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class FutoshikiTest {
    Futoshiki futoshiki;

    @BeforeEach
    public void setUp() {
        futoshiki = new Futoshiki();
    }

    @Test
    public void solveBruteForce() {
        try {
            assertTrue(futoshiki.solveBruteForce(), "Cannot solve empty Futoshiki brute force");
            assertTrue(futoshiki.isSolved(), "Not solved after brute force");
        } catch (Exception e) {
            fail("Do not expect exception here " + e);
        }
    }

    @Test
    public void testCloneable() {
        futoshiki.createRandomPuzzle();

        Futoshiki clonedFutoshiki = futoshiki.clone();
        try {
            for (Map.Entry<Point, Cell> entry : futoshiki.getCells().entrySet()) {
                Cell clonedCell = clonedFutoshiki.getCells().get(entry.getKey());
                assertNotNull(clonedCell, "Key not found");
                assertNotSame(entry.getValue(), clonedCell, "Cells not cloned");
                assertEquals(entry.getValue().getValue(), clonedCell.getValue(), "Cells not the same");
            }

            assertEquals(futoshiki.isSolved(), clonedFutoshiki.isSolved(), "Not same state after cloning");
            assertEquals(futoshiki.getTotalFilledCells(), clonedFutoshiki.getTotalFilledCells(), "Total filled cells not cloned");
            assertEquals(futoshiki.getTotalPossibleValues(), clonedFutoshiki.getTotalPossibleValues(), "Total possible values not cloned");
            assertEquals(futoshiki.isUnique(), clonedFutoshiki.isUnique(), "Uniqueness differs after cloning");

            assertTrue(futoshiki.solveBruteForce(), "Original not solvable");
            assertTrue(clonedFutoshiki.solveBruteForce(), "Clone not solvable");
            assertEquals(futoshiki.getTries(), clonedFutoshiki.getTries(), "Tries not the same");
        }
        catch (Exception e) {
            fail("Do not expect exception here " + e);
        }
    }

    @Test
    public void testCloneIsIndependent() {
        futoshiki.createRandomPuzzle();
        String before = futoshiki.toCLIString();

        Futoshiki clonedFutoshiki = futoshiki.clone();
        assertEquals(before, clonedFutoshiki.toCLIString(), "Clone does not match original");

        clonedFutoshiki.reset();
        assertEquals(before, futoshiki.toCLIString(), "Resetting the clone changed the original");
    }
}
