package vectordraw.model;

import vectordraw.visitor.ShapeVisitor;

/** Composite: Leaf. A circle given by its centre and radius. */
public class Circle extends Shape {
    private double cx;
    private double cy;
    private double radius;

    public Circle(double cx, double cy, double radius) {
        if (radius <= 0) throw new IllegalArgumentException("radius must be positive");
        this.cx = cx;
        this.cy = cy;
        this.radius = radius;
    }

    private Circle(Circle source) {
        super(source);
        this.cx = source.cx;
        this.cy = source.cy;
        this.radius = source.radius;
    }

    @Override public void move(double dx, double dy) { cx += dx; cy += dy; }
    @Override public Bounds getBounds() { return new Bounds(cx - radius, cy - radius, cx + radius, cy + radius); }
    @Override public String getType() { return "circle"; }
    @Override public Shape copy() { return new Circle(this); }
    @Override public void accept(ShapeVisitor visitor) { visitor.visitCircle(this); }

    @Override
    public String describe() {
        return String.format("#%d circle c=(%s,%s) r=%s %s", getId(), Fmt.num(cx), Fmt.num(cy), Fmt.num(radius), styleText());
    }

    public double getCx() { return cx; }
    public double getCy() { return cy; }
    public double getRadius() { return radius; }
}
