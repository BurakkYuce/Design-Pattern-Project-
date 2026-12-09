package vectordraw.command;

import vectordraw.memento.DrawingMemento;
import vectordraw.model.Drawing;

/**
 * Command: ConcreteCommand (memento-based). Restores a named checkpoint. Because it is a
 * command, even "restore" can be undone.
 */
public class RestoreSnapshotCommand extends SnapshotCommand {
    private final String name;
    private final DrawingMemento checkpoint;

    public RestoreSnapshotCommand(Drawing drawing, String name, DrawingMemento checkpoint) {
        super(drawing);
        this.name = name;
        this.checkpoint = checkpoint;
    }

    @Override
    protected void apply() {
        drawing.restore(checkpoint);
    }

    @Override
    public String getName() { return "restore '" + name + "'"; }
}
