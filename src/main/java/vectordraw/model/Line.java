package vectordraw.model;

import vectordraw.visitor.ShapeVisitor;

/** Composite: Leaf. A straight line segment (used as a connector in diagrams). */
public class Line extends Shape {
    private double x1;
    private double y1;
    private double x2;
    private double y2;

    public Line(double x1, double y1, double x2, double y2) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    private Line(Line source) {
        super(source);
        this.x1 = source.x1;
        this.y1 = source.y1;
        this.x2 = source.x2;
        this.y2 = source.y2;
    }

    @Override public void move(double dx, double dy) { x1 += dx; y1 += dy; x2 += dx; y2 += dy; }

    @Override
    public Bounds getBounds() {
        return new Bounds(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2), Math.max(y1, y2));
    }

    @Override public String getType() { return "line"; }
    @Override public Shape copy() { return new Line(this); }
    @Override public void accept(ShapeVisitor visitor) { visitor.visitLine(this); }

    @Override
    public String describe() {
        return String.format("#%d line (%s,%s)->(%s,%s) stroke=%s", getId(), Fmt.num(x1), Fmt.num(y1), Fmt.num(x2), Fmt.num(y2), getStroke());
    }

    public double getLength() { return Math.hypot(x2 - x1, y2 - y1); }
    public double getX1() { return x1; }
    public double getY1() { return y1; }
    public double getX2() { return x2; }
    public double getY2() { return y2; }
}
