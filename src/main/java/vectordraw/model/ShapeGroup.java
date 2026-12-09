package vectordraw.model;

import vectordraw.visitor.ShapeVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Composite: Composite. A group holds child shapes (which may themselves be groups) and
 * forwards operations such as move, getBounds and style changes to them.
 */
public class ShapeGroup extends Shape {

    private final List<Shape> children = new ArrayList<>();

    public ShapeGroup() { }

    public ShapeGroup(List<? extends Shape> shapes) {
        children.addAll(shapes);
    }

    /** Prototype: deep copy - every child is copied too, so the copy is fully independent. */
    private ShapeGroup(ShapeGroup source) {
        super(source);
        for (Shape child : source.children) {
            children.add(child.copy());
        }
    }

    // ---- child management (Composite) ---------------------------------------------------------

    public void add(Shape shape) { children.add(shape); }

    public boolean remove(Shape shape) { return children.remove(shape); }

    public List<Shape> getChildren() { return Collections.unmodifiableList(children); }

    // ---- operations forwarded to children -----------------------------------------------------

    @Override
    public void move(double dx, double dy) {
        for (Shape child : children) {
            child.move(dx, dy);
        }
    }

    @Override
    public Bounds getBounds() {
        Bounds result = null;
        for (Shape child : children) {
            Bounds b = child.getBounds();
            result = (result == null) ? b : result.union(b);
        }
        return result == null ? new Bounds(0, 0, 0, 0) : result;
    }

    @Override
    public void setStroke(String stroke) {
        super.setStroke(stroke);
        for (Shape child : children) child.setStroke(stroke);
    }

    @Override
    public void setFill(String fill) {
        super.setFill(fill);
        for (Shape child : children) child.setFill(fill);
    }

    @Override
    public Shape findById(int targetId) {
        if (getId() == targetId) return this;
        for (Shape child : children) {
            Shape found = child.findById(targetId);
            if (found != null) return found;
        }
        return null;
    }

    @Override public String getType() { return "group"; }
    @Override public Shape copy() { return new ShapeGroup(this); }
    @Override public void accept(ShapeVisitor visitor) { visitor.visitGroup(this); }

    @Override
    public String describe() {
        return String.format("#%d group (%d children) bounds=%s", getId(), children.size(), getBounds());
    }
}
