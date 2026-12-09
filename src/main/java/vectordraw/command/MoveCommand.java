package vectordraw.command;

import vectordraw.model.Drawing;
import vectordraw.model.Fmt;
import vectordraw.model.Shape;

/**
 * Command: ConcreteCommand. Moves a shape (leaf or whole group). Undo is the inverse
 * move, so no state needs to be stored - a cheap, operation-based undo.
 */
public class MoveCommand implements Command {
    private final Drawing drawing;
    private final int id;
    private final double dx;
    private final double dy;

    public MoveCommand(Drawing drawing, int id, double dx, double dy) {
        this.drawing = drawing;
        this.id = id;
        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void execute() {
        target().move(dx, dy);
    }

    @Override
    public void undo() {
        target().move(-dx, -dy);
    }

    private Shape target() {
        Shape shape = drawing.find(id);
        if (shape == null) throw new IllegalArgumentException("no shape #" + id);
        return shape;
    }

    @Override
    public String getName() {
        return "move #" + id + " by (" + Fmt.num(dx) + "," + Fmt.num(dy) + ")";
    }
}
