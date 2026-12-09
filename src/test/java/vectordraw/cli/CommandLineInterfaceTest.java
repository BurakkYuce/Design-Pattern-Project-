package vectordraw.cli;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** End-to-end: text commands drive all patterns together. */
class CommandLineInterfaceTest {

    private Editor editor;
    private CommandLineInterface cli;
    private ByteArrayOutputStream buffer;

    @BeforeEach
    void setUp() {
        editor = new Editor();
        buffer = new ByteArrayOutputStream();
        cli = new CommandLineInterface(editor, new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    private String run(String... lines) {
        buffer.reset();
        for (String line : lines) cli.execute(line);
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void tokenizerKeepsQuotedText() {
        assertEquals(List.of("add", "text", "1", "2", "Hello World"), CommandLineInterface.tokenize("add text 1 2 \"Hello World\""));
    }

    @Test
    void fullWorkflow() {
        run("add rect 0 0 10 10", "add circle 50 50 5", "group 1 2", "copy 3", "paste");
        assertEquals(2, editor.getDrawing().size());
        run("undo");
        assertEquals(1, editor.getDrawing().size());
        run("save s1", "delete 3");
        assertEquals(0, editor.getDrawing().size());
        run("restore s1");
        assertEquals(1, editor.getDrawing().size());
        String out = run("stats");
        assertTrue(out.contains("group=1"));
    }

    @Test
    void errorsAreReportedNotThrown() {
        assertTrue(run("move 99 1 1").contains("Error: no shape #99"));
        assertTrue(run("add circle x 1 2").contains("Error: expected a number"));
        assertTrue(run("add circle").contains("missing arguments"));
        assertTrue(run("paste").contains("clipboard is empty"));
        assertTrue(run("frobnicate").contains("Unknown command"));
    }

    @Test
    void labelChangesTextAndIsUndoable() {
        run("add text 0 20 \"Old\"", "label 1 \"New name\"");
        assertTrue(run("list").contains("\"New name\""));
        run("undo");
        assertTrue(run("list").contains("\"Old\""));
    }

    @Test
    void newCommandsAndFormatsAreAddedByRegistrationNotModification() {
        cli.registerAction(a -> buffer.writeBytes("hello\n".getBytes(StandardCharsets.UTF_8)), "hello");
        assertTrue(run("hello").contains("hello"));
        assertTrue(run("export bmp x.bmp").contains("unknown format"));
    }

    @Test
    void exitStopsTheLoop() {
        run("exit");
        assertFalse(cli.isRunning());
    }
}
