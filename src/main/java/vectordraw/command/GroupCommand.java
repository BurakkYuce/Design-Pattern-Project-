package vectordraw.command;

import vectordraw.model.Drawing;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Command: ConcreteCommand. Puts several top-level shapes into a new ShapeGroup (Composite).
 * The group takes the z-order position of its top-most member.
 *
 * Undo/redo come from SnapshotCommand (Memento), because writing the exact inverse of a
 * structural change (z-order of every member, the group's id on redo) is error-prone.
 */
public class GroupCommand extends SnapshotCommand {
    private final List<Integer> ids;
    private int groupId;

    public GroupCommand(Drawing drawing, List<Integer> ids) {
        super(drawing);
        this.ids = new ArrayList<>(new LinkedHashSet<>(ids));   // drop duplicates, keep order
        if (this.ids.size() < 2) throw new IllegalArgumentException("group needs at least two different shapes");
    }

    @Override
    protected void apply() {
        List<Shape> members = new ArrayList<>();
        for (int id : ids) {
            Shape shape = drawing.getTopLevel(id);
            if (shape == null) throw new IllegalArgumentException("no top-level shape #" + id);
            members.add(shape);
        }
        // keep the members in their current z-order inside the group
        members.sort(Comparator.comparingInt(s -> drawing.indexOf(s.getId())));
        int topIndex = drawing.indexOf(members.get(members.size() - 1).getId());
        for (Shape member : members) drawing.remove(member.getId());

        ShapeGroup group = new ShapeGroup(members);
        drawing.insert(topIndex - (members.size() - 1), group);
        groupId = group.getId();
    }

    @Override
    public String getName() {
        return "group " + ids + (groupId != 0 ? " -> #" + groupId : "");
    }

    public int getGroupId() { return groupId; }
}
