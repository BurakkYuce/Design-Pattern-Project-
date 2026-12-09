package vectordraw.cli;

import vectordraw.command.AddShapeCommand;
import vectordraw.command.ChangeStyleCommand;
import vectordraw.command.Command;
import vectordraw.command.CommandHistory;
import vectordraw.command.DeleteShapeCommand;
import vectordraw.command.GroupCommand;
import vectordraw.command.MoveCommand;
import vectordraw.command.RestoreSnapshotCommand;
import vectordraw.command.UngroupCommand;
import vectordraw.command.EditTextCommand;
import vectordraw.memento.DrawingMemento;
import vectordraw.memento.SnapshotManager;
import vectordraw.model.Drawing;
import vectordraw.model.Shape;
import vectordraw.prototype.Clipboard;
import vectordraw.prototype.PrototypeRegistry;

import java.util.List;

/**
 * Application core used by the CLI (and by the tests). It wires the patterns together:
 * every change goes through the CommandHistory (Command), checkpoints are kept by the
 * SnapshotManager (Memento caretaker), and copy/paste/templates use
 * Clipboard and PrototypeRegistry (Prototype). In the Command pattern this
 * class is the Client: it creates ConcreteCommands and gives them to the Invoker.
 */
public class Editor {

    public static final int DEFAULT_WIDTH = 800;
    public static final int DEFAULT_HEIGHT = 600;
    private static final double DEFAULT_PASTE_OFFSET = 20;

    private final Drawing drawing;
    private final CommandHistory history = new CommandHistory();
    private final SnapshotManager snapshots = new SnapshotManager();
    private final Clipboard clipboard = new Clipboard();
    private final PrototypeRegistry templates = PrototypeRegistry.withDefaults();
    private double nextPasteOffset = DEFAULT_PASTE_OFFSET;

    public Editor() {
        this(new Drawing(DEFAULT_WIDTH, DEFAULT_HEIGHT));
    }

    public Editor(Drawing drawing) {
        this.drawing = drawing;
    }

    // ---- editing (all undoable) ------------------------------------------------------------------

    public Shape add(Shape shape) {
        history.execute(new AddShapeCommand(drawing, shape));
        return shape;
    }

    public void move(int id, double dx, double dy) {
        history.execute(new MoveCommand(drawing, id, dx, dy));
    }

    public void delete(int id) {
        history.execute(new DeleteShapeCommand(drawing, id));
    }

    public int group(List<Integer> ids) {
        GroupCommand command = new GroupCommand(drawing, ids);
        history.execute(command);
        return command.getGroupId();
    }

    public void ungroup(int id) {
        history.execute(new UngroupCommand(drawing, id));
    }

    public void color(int id, String fill, String stroke) {
        history.execute(new ChangeStyleCommand(drawing, id, fill, stroke));
    }

    public void editText(int id, String content) {
        history.execute(new EditTextCommand(drawing, id, content));
    }

    // ---- Prototype: copy / paste / duplicate / templates -----------------------------------------

    public void copy(int id) {
        clipboard.copy(require(id));
        nextPasteOffset = DEFAULT_PASTE_OFFSET;
    }

    /** Pastes a clone of the clipboard; successive pastes cascade so they do not overlap. */
    public Shape paste() {
        Shape clone = clipboard.pasteCopy();
        if (clone == null) throw new IllegalStateException("clipboard is empty - use 'copy <id>' first");
        clone.move(nextPasteOffset, nextPasteOffset);
        nextPasteOffset += DEFAULT_PASTE_OFFSET;
        history.execute(new AddShapeCommand(drawing, clone, "paste"));
        return clone;
    }

    public Shape duplicate(int id, double dx, double dy) {
        Shape clone = require(id).copy();
        clone.move(dx, dy);
        history.execute(new AddShapeCommand(drawing, clone, "duplicate #" + id + " as"));
        return clone;
    }

    public void saveTemplate(String name, int id) {
        templates.register(name, require(id));
    }

    public Shape stamp(String name, double x, double y) {
        Shape clone = templates.create(name, x, y);
        history.execute(new AddShapeCommand(drawing, clone, "stamp " + name + " as"));
        return clone;
    }

    // ---- Command: undo / redo ----------------------------------------------------------------------

    public Command undo() { return history.undo(); }

    public Command redo() { return history.redo(); }

    // ---- Memento: named checkpoints ----------------------------------------------------------------

    public void saveSnapshot(String name) {
        snapshots.save(name, drawing.createMemento(name));
    }

    public void restoreSnapshot(String name) {
        DrawingMemento memento = snapshots.get(name);
        if (memento == null) throw new IllegalArgumentException("no snapshot named '" + name + "'");
        history.execute(new RestoreSnapshotCommand(drawing, name, memento));
    }

    // ---- accessors ---------------------------------------------------------------------------------

    private Shape require(int id) {
        Shape shape = drawing.find(id);
        if (shape == null) throw new IllegalArgumentException("no shape #" + id);
        return shape;
    }

    public Drawing getDrawing() { return drawing; }
    public CommandHistory getHistory() { return history; }
    public SnapshotManager getSnapshots() { return snapshots; }
    public PrototypeRegistry getTemplates() { return templates; }
}
