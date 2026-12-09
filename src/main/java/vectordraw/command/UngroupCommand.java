package vectordraw.command;

import vectordraw.model.Drawing;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;

/**
 * Command: ConcreteCommand. Dissolves a group; its children become top-level shapes at the
 * group's z-order position. Undo/redo come from SnapshotCommand (Memento).
 */
public class UngroupCommand extends SnapshotCommand {
    private final int groupId;

    public UngroupCommand(Drawing drawing, int groupId) {
        super(drawing);
        this.groupId = groupId;
    }

    @Override
    protected void apply() {
        if (!(drawing.getTopLevel(groupId) instanceof ShapeGroup group)) {
            throw new IllegalArgumentException("#" + groupId + " is not a top-level group");
        }
        int index = drawing.indexOf(groupId);
        drawing.remove(groupId);
        for (Shape child : group.getChildren()) drawing.insert(index++, child);
    }

    @Override
    public String getName() { return "ungroup #" + groupId; }
}
