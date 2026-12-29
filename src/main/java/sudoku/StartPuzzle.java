package sudoku;

import net.sourceforge.argparse4j.ArgumentParsers;
import net.sourceforge.argparse4j.helper.HelpScreenException;
import net.sourceforge.argparse4j.impl.Arguments;
import net.sourceforge.argparse4j.inf.ArgumentParser;
import net.sourceforge.argparse4j.inf.ArgumentParserException;
import net.sourceforge.argparse4j.inf.Namespace;
import sudoku.exceptions.CellContentException;
import sudoku.exceptions.IllegalFileFormatException;
import sudoku.futoshiki.SwingFutoshiki;
import sudoku.samurai.SwingSamurai;
import sudoku.sudoku.SwingSudoku;
import sudoku.supersudoku.SwingSuper;

import javax.swing.JOptionPane;
import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public class StartPuzzle {
    private static final Map<String, Consumer<String[]>> windows = new LinkedHashMap<>();

    static {
        windows.put(CLI.SUDOKU, SwingSudoku::main);
        windows.put(CLI.SAMURAI, SwingSamurai::main);
        windows.put(CLI.SUPER, SwingSuper::main);
        windows.put(CLI.FUTOSHIKI, SwingFutoshiki::main);
    }

    static Namespace parse(String... args) throws ArgumentParserException {
        ArgumentParser parser = ArgumentParsers.newFor("StartPuzzle").build()
                .description("Choose a puzzle or run without arguments for the Swing chooser.");
        var mode = parser.addMutuallyExclusiveGroup();
        mode.addArgument("--cli").action(Arguments.storeTrue()).help("Play in the terminal (default)");
        mode.addArgument("--swing").action(Arguments.storeTrue()).help("Open a desktop window");

        var puzzle = parser.addMutuallyExclusiveGroup().required(true);
        puzzle.addArgument("-p", "--puzzle").choices(windows.keySet());
        for (String name : windows.keySet()) {
            puzzle.addArgument("--" + name.toLowerCase(Locale.ROOT))
                    .dest("puzzle").action(Arguments.storeConst()).setConst(name);
        }
        parser.addArgument("-i", "--input").help("Load a puzzle from a file");
        parser.addArgument("-s", "--size").type(Integer.class)
                .choices(Arguments.range(2, 16)).help("Futoshiki size in CLI mode");

        Namespace options = parser.parseArgs(args);
        if (options.get("size") != null &&
                (options.getBoolean("swing") || !CLI.FUTOSHIKI.equals(options.getString("puzzle")))) {
            throw new ArgumentParserException("--size requires Futoshiki in CLI mode", parser);
        }
        return options;
    }

    private static void choosePuzzle() {
        Object choice = JOptionPane.showInputDialog(null, "Puzzle", "Start Puzzle",
                JOptionPane.PLAIN_MESSAGE, null, windows.keySet().toArray(), CLI.SUDOKU);
        if (choice != null) {
            windows.get(choice).accept(new String[0]);
        }
    }

    public static void main(String[] args) {
        if (args.length == 0 && !GraphicsEnvironment.isHeadless()) {
            EventQueue.invokeLater(StartPuzzle::choosePuzzle);
            return;
        }
        try {
            Namespace options = parse(args);
            if (options.getBoolean("swing")) {
                if (GraphicsEnvironment.isHeadless()) {
                    System.err.println("--swing requires a graphical display");
                    System.exit(2);
                }
                String input = options.getString("input");
                windows.get(options.getString("puzzle")).accept(
                        input == null ? new String[0] : new String[]{"--input", input});
            } else {
                new CLI(options).run();
            }
        } catch (HelpScreenException e) {
            // argparse4j has already printed the help.
        } catch (ArgumentParserException e) {
            e.getParser().handleError(e);
            System.exit(2);
        } catch (IOException | IllegalFileFormatException | CellContentException e) {
            System.err.println("Error " + e);
            System.exit(1);
        }
    }
}
