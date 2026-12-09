package vectordraw.model;

import vectordraw.visitor.ShapeVisitor;

/** Composite: Leaf. A text label anchored at its baseline-left point (used for diagram labels). */
public class Text extends Shape {
    /** Approximate glyph width relative to font size, used only for bounding boxes. */
    private static final double CHAR_WIDTH_RATIO = 0.6;

    private double x;
    private double y;
    private String content;
    private double fontSize;

    public Text(double x, double y, String content, double fontSize) {
        if (content == null || content.isEmpty()) throw new IllegalArgumentException("text must not be empty");
        if (fontSize <= 0) throw new IllegalArgumentException("font size must be positive");
        this.x = x;
        this.y = y;
        this.content = content;
        this.fontSize = fontSize;
        setFill(DEFAULT_STROKE);    // text is drawn with its fill colour
        setStroke("none");
    }

    private Text(Text source) {
        super(source);
        this.x = source.x;
        this.y = source.y;
        this.content = source.content;
        this.fontSize = source.fontSize;
    }

    @Override public void move(double dx, double dy) { x += dx; y += dy; }

    @Override
    public Bounds getBounds() {
        return new Bounds(x, y - fontSize, x + content.length() * fontSize * CHAR_WIDTH_RATIO, y);
    }

    @Override public String getType() { return "text"; }
    @Override public Shape copy() { return new Text(this); }
    @Override public void accept(ShapeVisitor visitor) { visitor.visitText(this); }

    @Override
    public String describe() {
        return String.format("#%d text (%s,%s) \"%s\" size=%s color=%s", getId(), Fmt.num(x), Fmt.num(y), content, Fmt.num(fontSize), getFill());
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public String getContent() { return content; }

    public void setContent(String content) {
        if (content == null || content.isEmpty()) throw new IllegalArgumentException("text must not be empty");
        this.content = content;
    }
    public double getFontSize() { return fontSize; }
}
