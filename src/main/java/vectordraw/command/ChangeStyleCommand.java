package vectordraw.command;

import vectordraw.model.Drawing;
import vectordraw.model.Shape;

/** Command: ConcreteCommand (memento-based undo). Changes fill and/or stroke colour of a shape or group. */
public class ChangeStyleCommand extends SnapshotCommand {
    private final int id;
    private final String fill;
    private final String stroke;

    /** fill / stroke: new colour, or null to keep the current one */
    public ChangeStyleCommand(Drawing drawing, int id, String fill, String stroke) {
        super(drawing);
        this.id = id;
        this.fill = fill;
        this.stroke = stroke;
    }

    @Override
    protected void apply() {
        Shape shape = drawing.find(id);
        if (shape == null) throw new IllegalArgumentException("no shape #" + id);
        if (fill != null) shape.setFill(fill);
        if (stroke != null) shape.setStroke(stroke);
    }

    @Override
    public String getName() {
        return "color #" + id + (fill != null ? " fill=" + fill : "") + (stroke != null ? " stroke=" + stroke : "");
    }
}
