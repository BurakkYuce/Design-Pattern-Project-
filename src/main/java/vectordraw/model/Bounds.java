package vectordraw.model;

/**
 * Axis-aligned bounding box of a shape. Immutable value object.
 */
public record Bounds(double minX, double minY, double maxX, double maxY) {

    public double width()  { return maxX - minX; }
    public double height() { return maxY - minY; }

    /** Smallest box that contains both this box and other. */
    public Bounds union(Bounds other) {
        if (other == null) return this;
        return new Bounds(Math.min(minX, other.minX), Math.min(minY, other.minY),
                          Math.max(maxX, other.maxX), Math.max(maxY, other.maxY));
    }

    @Override
    public String toString() {
        return String.format("[%s,%s .. %s,%s]", Fmt.num(minX), Fmt.num(minY), Fmt.num(maxX), Fmt.num(maxY));
    }
}
