package vectordraw.model;

import vectordraw.visitor.ShapeVisitor;

/** Composite: Leaf. An axis-aligned rectangle given by its top-left corner and size. */
public class Rectangle extends Shape {
    private double x;
    private double y;
    private double width;
    private double height;

    public Rectangle(double x, double y, double width, double height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("width and height must be positive");
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    private Rectangle(Rectangle source) {
        super(source);
        this.x = source.x;
        this.y = source.y;
        this.width = source.width;
        this.height = source.height;
    }

    @Override public void move(double dx, double dy) { x += dx; y += dy; }
    @Override public Bounds getBounds() { return new Bounds(x, y, x + width, y + height); }
    @Override public String getType() { return "rect"; }
    @Override public Shape copy() { return new Rectangle(this); }
    @Override public void accept(ShapeVisitor visitor) { visitor.visitRectangle(this); }

    @Override
    public String describe() {
        return String.format("#%d rect (%s,%s) %sx%s %s", getId(), Fmt.num(x), Fmt.num(y), Fmt.num(width), Fmt.num(height), styleText());
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
}
