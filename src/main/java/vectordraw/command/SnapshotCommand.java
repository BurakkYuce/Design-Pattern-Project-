package vectordraw.command;

import vectordraw.memento.DrawingMemento;
import vectordraw.model.Drawing;

/**
 * Command + Memento. Base class for edits whose inverse is hard to compute (e.g. recolouring a
 * group whose children all had different colours, or restoring a checkpoint). Instead of
 * computing an inverse, the command stores a memento of the drawing before it runs and
 * restores it on undo. Subclasses only implement apply().
 */
public abstract class SnapshotCommand implements Command {
    protected final Drawing drawing;
    private DrawingMemento before;
    private DrawingMemento after;

    protected SnapshotCommand(Drawing drawing) {
        this.drawing = drawing;
    }

    @Override
    public final void execute() {
        if (after != null) {            // redo: jump straight to the saved result
            drawing.restore(after);
            return;
        }
        before = drawing.createMemento("before " + getName());
        apply();
        after = drawing.createMemento("after " + getName());
    }

    @Override
    public final void undo() {
        drawing.restore(before);
    }

    /** The actual change. Called once; redo re-uses the stored "after" memento. */
    protected abstract void apply();
}
