package vectordraw.model;

import vectordraw.visitor.ShapeVisitor;

/**
 * Base class of every drawable element.
 *
 * Pattern roles:
 * - Composite: Component. Leaves (Circle, Rectangle, Line, Text) and the composite
 *   (ShapeGroup) share this interface, so clients treat a single shape and a group the same way.
 * - Prototype: Prototype. copy() returns a deep copy, used for copy/paste, duplicate and
 *   templates without knowing the concrete class.
 * - Visitor: Element. accept() does double dispatch, so new operations (SVG/JSON/PNG/HTML
 *   export, statistics) are added without changing the shape classes.
 */
public abstract class Shape {

    public static final String DEFAULT_STROKE = "black";
    public static final String DEFAULT_FILL = "none";

    /** 0 means "not yet placed on a drawing"; the Drawing assigns real ids. */
    private int id;
    private String stroke = DEFAULT_STROKE;
    private String fill = DEFAULT_FILL;

    protected Shape() { }

    /** Copy constructor used by the concrete copy() implementations. */
    protected Shape(Shape source) {
        this.id = 0;                 // a copy is a new shape, it gets a fresh id when added
        this.stroke = source.stroke;
        this.fill = source.fill;
    }

    // ---- Composite operations -------------------------------------------------------------

    /** Translates the shape by (dx, dy). A group moves all of its children. */
    public abstract void move(double dx, double dy);

    /** Bounding box of the shape. A group returns the union of its children's boxes. */
    public abstract Bounds getBounds();

    /** Human readable type name, e.g. "circle". */
    public abstract String getType();

    /** Short description used by the list command. */
    public abstract String describe();

    /** Finds this shape or a descendant with the given id; leaves only check themselves. */
    public Shape findById(int targetId) {
        return id == targetId ? this : null;
    }

    // ---- Prototype ---------------------------------------------------------------------------

    /** Returns a deep, independent copy of this shape (id reset to 0). */
    public abstract Shape copy();

    // ---- Visitor -----------------------------------------------------------------------------

    /** Double dispatch: calls the visitor method that matches the concrete class. */
    public abstract void accept(ShapeVisitor visitor);

    // ---- Style -------------------------------------------------------------------------------

    public String getStroke() { return stroke; }
    public String getFill()   { return fill; }

    public void setStroke(String stroke) { this.stroke = stroke; }
    public void setFill(String fill)     { this.fill = fill; }

    public int getId() { return id; }

    /** Package-private: only the Drawing hands out ids. */
    void setId(int id) { this.id = id; }

    protected String styleText() {
        return "stroke=" + stroke + " fill=" + fill;
    }

    @Override
    public String toString() {
        return describe();
    }
}
