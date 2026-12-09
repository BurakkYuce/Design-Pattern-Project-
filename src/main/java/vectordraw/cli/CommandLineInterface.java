package vectordraw.cli;

import vectordraw.command.Command;
import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.Shape;
import vectordraw.model.Text;
import vectordraw.visitor.HtmlExportVisitor;
import vectordraw.visitor.JsonExportVisitor;
import vectordraw.visitor.PngExportVisitor;
import vectordraw.visitor.StatisticsVisitor;
import vectordraw.visitor.SvgExportVisitor;
import vectordraw.visitor.TreePrintVisitor;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

import static vectordraw.model.Fmt.num;

/** Parses text commands and calls the Editor. Used for interactive mode and scripts. */
public class CommandLineInterface {

    private static final String HELP = """
            Shapes
              add circle <cx> <cy> <r>               add rect <x> <y> <w> <h>
              add line <x1> <y1> <x2> <y2>           add text <x> <y> "<text>" [size]
            Editing (undoable)
              move <id> <dx> <dy>                    delete <id>
              group <id> <id> [...]                  ungroup <id>
              color <id> <fill> [stroke]             (colour names, #rrggbb or none)
              label <text-id> "<new text>"
              undo | redo | history
            Prototype (cloning)
              copy <id> | paste                      duplicate <id> [dx dy]
              template list                          template save <name> <id>
              stamp <template> <x> <y>
            Memento (checkpoints)
              save <name> | restore <name> | snapshots
            Visitor (operations on the whole tree)
              list | stats
              export svg|json|png|html <file>
            Other
              run <file> | help | exit
            """;

    /** One CLI command: receives the tokenized line (args.get(0) is the command name). */
    @FunctionalInterface
    public interface Action {
        void run(List<String> args) throws IOException;
    }

    /** Writes the drawing to a file in one format. */
    @FunctionalInterface
    public interface Exporter {
        void write(Drawing drawing, Path path) throws IOException;
    }

    /** Builds a shape from the arguments of an "add" command (args.get(2) is the first number). */
    @FunctionalInterface
    public interface ShapeParser {
        Shape parse(List<String> args);
    }

    private final Editor editor;
    private final PrintStream out;
    private boolean running = true;

    // Lookup tables instead of switch statements: a new command, export format or shape
    // type is added by registering it, without modifying the dispatch code (Open/Closed).
    private final Map<String, Action> actions = new LinkedHashMap<>();
    private final Map<String, Exporter> exporters = new LinkedHashMap<>();
    private final Map<String, ShapeParser> shapeParsers = new LinkedHashMap<>();

    public CommandLineInterface(Editor editor, PrintStream out) {
        this.editor = editor;
        this.out = out;
        registerShapes();
        registerExporters();
        registerActions();
    }

    // ---- registration ---------------------------------------------------------------

    public void registerAction(Action action, String... names) {
        for (String name : names) actions.put(name, action);
    }

    public void registerExporter(String format, Exporter exporter) {
        exporters.put(format, exporter);
    }

    public void registerShape(String type, ShapeParser parser) {
        shapeParsers.put(type, parser);
    }

    private void registerShapes() {
        registerShape("circle", a -> new Circle(d(a, 2), d(a, 3), d(a, 4)));
        registerShape("rect", a -> new Rectangle(d(a, 2), d(a, 3), d(a, 4), d(a, 5)));
        registerShape("line", a -> new Line(d(a, 2), d(a, 3), d(a, 4), d(a, 5)));
        registerShape("text", a -> new Text(d(a, 2), d(a, 3), a.get(4), a.size() > 5 ? d(a, 5) : 16));
    }

    private void registerExporters() {
        registerExporter("svg", (d, p) -> Files.writeString(p, SvgExportVisitor.export(d), StandardCharsets.UTF_8));
        registerExporter("json", (d, p) -> Files.writeString(p, JsonExportVisitor.export(d), StandardCharsets.UTF_8));
        registerExporter("png", (d, p) -> PngExportVisitor.export(d, p.toFile()));
        registerExporter("html", (d, p) -> Files.writeString(p, HtmlExportVisitor.export(d), StandardCharsets.UTF_8));
    }

    private void registerActions() {
        registerAction(this::add, "add");
        registerAction(a -> {
            editor.move(i(a, 1), d(a, 2), d(a, 3));
            out.println("Moved #" + i(a, 1) + ".");
        }, "move");
        registerAction(a -> {
            editor.delete(i(a, 1));
            out.println("Deleted #" + i(a, 1) + ".");
        }, "delete", "del");
        registerAction(a -> {
            List<Integer> ids = new ArrayList<>();
            for (int k = 1; k < a.size(); k++) ids.add(i(a, k));
            out.println("Created group #" + editor.group(ids) + ".");
        }, "group");
        registerAction(a -> {
            editor.ungroup(i(a, 1));
            out.println("Ungrouped #" + i(a, 1) + ".");
        }, "ungroup");
        registerAction(a -> {
            String stroke = a.size() > 3 ? a.get(3) : null;
            editor.color(i(a, 1), a.get(2), stroke);
            out.println("Changed colour of #" + i(a, 1) + ".");
        }, "color", "colour");
        registerAction(a -> {
            editor.editText(i(a, 1), a.get(2));
            out.println("Changed text of #" + i(a, 1) + ".");
        }, "label");
        registerAction(a -> {
            Command c = editor.undo();
            out.println(c == null ? "Nothing to undo." : "Undone: " + c.getName());
        }, "undo");
        registerAction(a -> {
            Command c = editor.redo();
            out.println(c == null ? "Nothing to redo." : "Redone: " + c.getName());
        }, "redo");
        registerAction(a -> history(), "history");
        registerAction(a -> {
            editor.copy(i(a, 1));
            out.println("Copied #" + i(a, 1) + " to the clipboard.");
        }, "copy");
        registerAction(a -> out.println("Pasted as #" + editor.paste().getId() + "."), "paste");
        registerAction(a -> {
            double dx = a.size() > 2 ? d(a, 2) : 20;
            double dy = a.size() > 3 ? d(a, 3) : 20;
            out.println("Duplicated #" + i(a, 1) + " as #" + editor.duplicate(i(a, 1), dx, dy).getId() + ".");
        }, "duplicate", "dup");
        registerAction(this::template, "template");
        registerAction(a -> {
            Shape s = editor.stamp(a.get(1), d(a, 2), d(a, 3));
            out.println("Stamped '" + a.get(1) + "' as #" + s.getId() + ".");
        }, "stamp");
        registerAction(a -> {
            editor.saveSnapshot(a.get(1));
            out.println("Saved snapshot '" + a.get(1) + "'.");
        }, "save");
        registerAction(a -> {
            editor.restoreSnapshot(a.get(1));
            out.println("Restored snapshot '" + a.get(1) + "' (undo to go back).");
        }, "restore");
        registerAction(a -> printList(editor.getSnapshots().describeAll(), "No snapshots yet."), "snapshots");
        registerAction(a -> out.print(TreePrintVisitor.print(editor.getDrawing())), "list", "ls");
        registerAction(a -> stats(), "stats");
        registerAction(this::export, "export");
        registerAction(a -> runScript(a.get(1)), "run");
        registerAction(a -> out.print(HELP), "help", "?");
        registerAction(a -> running = false, "exit", "quit");
    }

    // ---- input loop -----------------------------------------------------------------

    /** Reads commands until "exit" or end of input. */
    public void run(BufferedReader in, boolean interactive) throws IOException {
        String line;
        while (running) {
            if (interactive) {
                out.print("draw> ");
                out.flush();
            }
            line = in.readLine();
            if (line == null) break;
            if (!interactive && !line.isBlank() && !line.trim().startsWith("#")) {
                out.println("draw> " + line.trim());
            }
            execute(line);
        }
    }

    /** Executes one command line; errors are reported, never thrown, so the session continues. */
    public void execute(String line) {
        List<String> args = tokenize(line);
        if (args.isEmpty() || args.get(0).startsWith("#")) return;
        try {
            dispatch(args);
        } catch (NumberFormatException e) {
            out.println("Error: expected a number but got " + e.getMessage().replace("For input string: ", ""));
        } catch (IndexOutOfBoundsException e) {
            out.println("Error: missing arguments. Type 'help' for usage.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            out.println("Error: could not write file: " + e.getMessage());
        }
    }

    public boolean isRunning() { return running; }

    /** Looks the command up in the table; no switch statement to modify for new commands. */
    private void dispatch(List<String> a) throws IOException {
        Action action = actions.get(a.get(0).toLowerCase(Locale.ROOT));
        if (action == null) {
            out.println("Unknown command '" + a.get(0) + "'. Type 'help'.");
            return;
        }
        action.run(a);
    }

    // ---- command implementations ----------------------------------------------------

    private void add(List<String> a) {
        ShapeParser parser = shapeParsers.get(a.get(1).toLowerCase(Locale.ROOT));
        if (parser == null) {
            throw new IllegalArgumentException("unknown shape type '" + a.get(1) + "' " + shapeParsers.keySet());
        }
        Shape shape = parser.parse(a);
        editor.add(shape);
        out.println("Added " + shape.describe());
    }

    private void template(List<String> a) {
        String sub = a.size() > 1 ? a.get(1).toLowerCase(Locale.ROOT) : "list";
        if (sub.equals("list")) {
            printList(editor.getTemplates().describeAll(), "No templates.");
        } else if (sub.equals("save")) {
            editor.saveTemplate(a.get(2), i(a, 3));
            out.println("Saved #" + i(a, 3) + " as template '" + a.get(2) + "'.");
        } else {
            throw new IllegalArgumentException("use 'template list' or 'template save <name> <id>'");
        }
    }

    private void history() {
        List<String> done = editor.getHistory().getUndoNames();
        List<String> undone = editor.getHistory().getRedoNames();
        if (done.isEmpty() && undone.isEmpty()) {
            out.println("History is empty.");
            return;
        }
        for (int k = 0; k < done.size(); k++) out.println("  " + (k + 1) + ". " + done.get(k));
        for (String name : undone) out.println("  (undone) " + name);
    }

    private void stats() {
        StatisticsVisitor s = StatisticsVisitor.of(editor.getDrawing());
        out.println("Shapes by type: " + (s.getCounts().isEmpty() ? "none" : s.getCounts()));
        out.println("Total filled area: " + num(Math.round(s.getTotalArea() * 100) / 100.0));
        out.println("Total line length: " + num(Math.round(s.getTotalLineLength() * 100) / 100.0));
        out.println("Deepest group nesting: " + s.getMaxGroupDepth());
    }

    private void export(List<String> a) throws IOException {
        String format = a.get(1).toLowerCase(Locale.ROOT);
        Exporter exporter = exporters.get(format);
        if (exporter == null) {
            throw new IllegalArgumentException("unknown format '" + a.get(1) + "' " + exporters.keySet());
        }
        Path path = Path.of(a.get(2));
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        exporter.write(editor.getDrawing(), path);
        out.println("Exported " + format.toUpperCase(Locale.ROOT) + " to " + path);
    }

    private void runScript(String file) throws IOException {
        File f = new File(file);
        if (!f.isFile()) throw new IllegalArgumentException("script not found: " + file);
        try (BufferedReader reader = Files.newBufferedReader(f.toPath(), StandardCharsets.UTF_8)) {
            run(reader, false);
        }
    }

    private void printList(List<String> lines, String emptyText) {
        if (lines.isEmpty()) out.println(emptyText);
        for (String l : lines) out.println("  " + l);
    }

    private static int i(List<String> a, int index) { return Integer.parseInt(a.get(index).replace("#", "")); }

    private static double d(List<String> a, int index) { return Double.parseDouble(a.get(index)); }

    /** Splits on whitespace but keeps "quoted text" together. */
    static List<String> tokenize(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean hasToken = false;
        for (char ch : line.trim().toCharArray()) {
            if (ch == '"') {
                inQuotes = !inQuotes;
                hasToken = true;
            } else if (Character.isWhitespace(ch) && !inQuotes) {
                if (hasToken) tokens.add(current.toString());
                current.setLength(0);
                hasToken = false;
            } else {
                current.append(ch);
                hasToken = true;
            }
        }
        if (hasToken) tokens.add(current.toString());
        return tokens;
    }
}
