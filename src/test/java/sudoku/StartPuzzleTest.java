package sudoku;

import net.sourceforge.argparse4j.inf.ArgumentParserException;
import org.junit.jupiter.api.Test;
import sudoku.futoshiki.Futoshiki;
import sudoku.samurai.Samurai;
import sudoku.sudoku.Sudoku;
import sudoku.supersudoku.SuperSudoku;

import static org.junit.jupiter.api.Assertions.*;

class StartPuzzleTest {
    @Test
    void cliStartsEachPuzzle() throws Exception {
        assertInstanceOf(Sudoku.class, new CLI(StartPuzzle.parse("--cli", "--sudoku")).puzzle);
        assertInstanceOf(Samurai.class, new CLI(StartPuzzle.parse("--cli", "--samurai")).puzzle);
        assertInstanceOf(SuperSudoku.class, new CLI(StartPuzzle.parse("--cli", "--super")).puzzle);
        Puzzle puzzle = new CLI(StartPuzzle.parse("--cli", "--futoshiki", "-s", "6")).puzzle;
        assertInstanceOf(Futoshiki.class, puzzle);
        assertEquals(6, puzzle.getMaxValue());
    }

    @Test
    void originalPuzzleOptionStillDefaultsToCli() throws Exception {
        var options = StartPuzzle.parse("-p", "Sudoku", "-i", "examples/11336.sudoku");
        assertFalse(options.getBoolean("swing"));
        assertEquals(3, new CLI(options).puzzle.getValue(2, 2));
    }

    @Test
    void swingAcceptsAnInputPathWithSpaces() throws Exception {
        var options = StartPuzzle.parse("--swing", "--samurai", "--input", "my puzzle.samurai");
        assertTrue(options.getBoolean("swing"));
        assertEquals("Samurai", options.getString("puzzle"));
        assertEquals("my puzzle.samurai", options.getString("input"));
    }

    @Test
    void requiresOnePuzzleAndRejectsConflictingModes() {
        assertThrows(ArgumentParserException.class, () -> StartPuzzle.parse("--cli"));
        assertThrows(ArgumentParserException.class, () -> StartPuzzle.parse("--sudoku", "--super"));
        assertThrows(ArgumentParserException.class, () -> StartPuzzle.parse("--cli", "--swing", "--sudoku"));
    }

    @Test
    void onlyCliFutoshikiAcceptsSize() {
        assertThrows(ArgumentParserException.class, () -> StartPuzzle.parse("--sudoku", "-s", "5"));
        assertThrows(ArgumentParserException.class, () -> StartPuzzle.parse("--swing", "--futoshiki", "-s", "5"));
        assertThrows(ArgumentParserException.class, () -> StartPuzzle.parse("--futoshiki", "-s", "1"));
        assertThrows(ArgumentParserException.class, () -> StartPuzzle.parse("--futoshiki", "-s", "17"));
    }
}
