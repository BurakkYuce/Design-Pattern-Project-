package vectordraw.command;

import vectordraw.model.Drawing;
import vectordraw.model.Shape;

/** Command: ConcreteCommand. Removes a top-level shape and remembers its z-order position. */
public class DeleteShapeCommand implements Command {
    private final Drawing drawing;
    private final int id;
    private Shape removed;
    private int index;

    public DeleteShapeCommand(Drawing drawing, int id) {
        this.drawing = drawing;
        this.id = id;
    }

    @Override
    public void execute() {
        index = drawing.indexOf(id);
        if (index < 0) throw new IllegalArgumentException("no top-level shape #" + id);
        removed = drawing.remove(id);
    }

    @Override
    public void undo() {
        drawing.insert(index, removed);
    }

    @Override
    public String getName() { return "delete #" + id; }
}
