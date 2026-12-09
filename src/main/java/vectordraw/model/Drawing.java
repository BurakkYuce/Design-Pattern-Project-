package vectordraw.model;

import vectordraw.memento.DrawingMemento;
import vectordraw.visitor.ShapeVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The document being edited: an ordered list of top-level shapes (later in the list = drawn on top).
 *
 * Pattern roles:
 * - Command: Receiver. Concrete commands call these methods to change the document.
 * - Memento: Originator. createMemento() and restore() save and restore the whole state
 *   without exposing its internals to the caretaker.
 * - Visitor: Object structure. accept() lets a visitor walk all shapes.
 */
public class Drawing {

    private final int width;
    private final int height;
    private final List<Shape> shapes = new ArrayList<>();
    private int nextId = 1;

    public Drawing(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    /** Adds a shape on top of the drawing. Unplaced shapes (id 0) and their children get fresh ids. */
    public void add(Shape shape) {
        insert(shapes.size(), shape);
    }

    /** Inserts a shape at a z-order position (used by undo to put a shape back where it was). */
    public void insert(int index, Shape shape) {
        assignIds(shape);
        shapes.add(Math.max(0, Math.min(index, shapes.size())), shape);
    }

    private void assignIds(Shape shape) {
        if (shape.getId() == 0) {
            shape.setId(nextId++);
        } else {
            nextId = Math.max(nextId, shape.getId() + 1);
        }
        if (shape instanceof ShapeGroup group) {
            for (Shape child : group.getChildren()) assignIds(child);
        }
    }

    /** Removes a top-level shape and returns it, or null if there is no top-level shape with that id. */
    public Shape remove(int id) {
        int index = indexOf(id);
        return index < 0 ? null : shapes.remove(index);
    }

    /** Index (z-order) of a top-level shape, or -1. */
    public int indexOf(int id) {
        for (int i = 0; i < shapes.size(); i++) {
            if (shapes.get(i).getId() == id) return i;
        }
        return -1;
    }

    /** Top-level shape with the given id, or null. */
    public Shape getTopLevel(int id) {
        int index = indexOf(id);
        return index < 0 ? null : shapes.get(index);
    }

    /** Any shape with the given id, also inside groups, or null. */
    public Shape find(int id) {
        for (Shape shape : shapes) {
            Shape found = shape.findById(id);
            if (found != null) return found;
        }
        return null;
    }

    public List<Shape> getShapes() { return Collections.unmodifiableList(shapes); }

    public int size() { return shapes.size(); }

    public void accept(ShapeVisitor visitor) {
        for (Shape shape : shapes) shape.accept(visitor);
    }

    // ---- Memento (Originator) -----------------------------------------------------------------

    /** Captures the full state. Shapes are deep-copied (Prototype) so later edits cannot leak in. */
    public DrawingMemento createMemento(String label) {
        List<Shape> copies = new ArrayList<>();
        for (Shape shape : shapes) copies.add(copyKeepingIds(shape));
        return new Snapshot(label, copies, nextId);
    }

    /** Restores the state captured in a memento. The memento itself is not modified. */
    public void restore(DrawingMemento memento) {
        if (!(memento instanceof Snapshot snapshot)) {
            throw new IllegalArgumentException("memento was not created by a Drawing");
        }
        shapes.clear();
        for (Shape shape : snapshot.shapes) shapes.add(copyKeepingIds(shape));
        // never hand out an id twice, even after going back in time
        nextId = Math.max(nextId, snapshot.nextId);
    }

    /**
     * Memento: the concrete memento. It is private to the Originator, so only Drawing
     * can read the saved shapes (wide interface). Caretakers only see the narrow
     * DrawingMemento interface (label and creation time) and cannot change the state.
     */
    private static final class Snapshot implements DrawingMemento {
        private final String label;
        private final java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();
        private final List<Shape> shapes;
        private final int nextId;

        private Snapshot(String label, List<Shape> shapes, int nextId) {
            this.label = label;
            this.shapes = List.copyOf(shapes);
            this.nextId = nextId;
        }

        @Override public String getLabel() { return label; }
        @Override public java.time.LocalDateTime getCreatedAt() { return createdAt; }
        @Override public int getShapeCount() { return shapes.size(); }
    }

    /** Deep copy that keeps the original ids (a memento must describe the same shapes). */
    private static Shape copyKeepingIds(Shape original) {
        Shape copy = original.copy();
        copyIds(original, copy);
        return copy;
    }

    private static void copyIds(Shape from, Shape to) {
        to.setId(from.getId());
        if (from instanceof ShapeGroup g1 && to instanceof ShapeGroup g2) {
            for (int i = 0; i < g1.getChildren().size(); i++) {
                copyIds(g1.getChildren().get(i), g2.getChildren().get(i));
            }
        }
    }
}
