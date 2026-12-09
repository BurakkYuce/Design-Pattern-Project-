package vectordraw.command;

import vectordraw.model.Drawing;
import vectordraw.model.Shape;

/** Command: ConcreteCommand. Adds a new shape (or a pasted/stamped copy) to the drawing. */
public class AddShapeCommand implements Command {
    private final Drawing drawing;
    private Shape shape;
    private final String label;

    public AddShapeCommand(Drawing drawing, Shape shape) {
        this(drawing, shape, "add");
    }

    /** @param label verb shown in the history, e.g. "paste" or "stamp node" */
    public AddShapeCommand(Drawing drawing, Shape shape, String label) {
        this.drawing = drawing;
        this.shape = shape;
        this.label = label;
    }

    @Override
    public void execute() {
        drawing.add(shape);     // first run assigns an id; redo re-uses it
    }

    @Override
    public void undo() {
        // keep the object that is actually in the drawing now (a memento restore may have
        // replaced the original with a copy), so redo puts back exactly what was removed
        Shape removed = drawing.remove(shape.getId());
        if (removed != null) shape = removed;
    }

    @Override
    public String getName() {
        return label + " " + shape.getType() + " #" + shape.getId();
    }
}
