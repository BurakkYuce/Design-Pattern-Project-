package vectordraw.visitor;

import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;
import vectordraw.model.Text;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;

/** Visitor: ConcreteVisitor. Rasterises the drawing with Java2D and writes a PNG file. */
public class PngExportVisitor implements ShapeVisitor {

    private static final Map<String, Color> NAMED = Map.ofEntries(
            Map.entry("black", Color.BLACK), Map.entry("white", Color.WHITE),
            Map.entry("red", Color.RED), Map.entry("green", new Color(0, 128, 0)),
            Map.entry("blue", Color.BLUE), Map.entry("yellow", Color.YELLOW),
            Map.entry("orange", Color.ORANGE), Map.entry("gray", Color.GRAY),
            Map.entry("grey", Color.GRAY), Map.entry("purple", new Color(128, 0, 128)),
            Map.entry("pink", Color.PINK), Map.entry("cyan", Color.CYAN),
            Map.entry("lightblue", new Color(173, 216, 230)), Map.entry("lightyellow", new Color(255, 255, 224)),
            Map.entry("lightgreen", new Color(144, 238, 144)), Map.entry("lightgray", Color.LIGHT_GRAY));

    private final Graphics2D g;

    private PngExportVisitor(Graphics2D g) {
        this.g = g;
    }

    /** Renders the drawing into an image (also used by the unit tests). */
    public static BufferedImage render(Drawing drawing) {
        BufferedImage image = new BufferedImage(drawing.getWidth(), drawing.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, drawing.getWidth(), drawing.getHeight());
        g.setStroke(new BasicStroke(2f));
        drawing.accept(new PngExportVisitor(g));
        g.dispose();
        return image;
    }

    public static void export(Drawing drawing, File file) throws IOException {
        ImageIO.write(render(drawing), "png", file);
    }

    @Override
    public void visitCircle(Circle c) {
        paint(c, new Ellipse2D.Double(c.getCx() - c.getRadius(), c.getCy() - c.getRadius(), 2 * c.getRadius(), 2 * c.getRadius()));
    }

    @Override
    public void visitRectangle(Rectangle r) {
        paint(r, new Rectangle2D.Double(r.getX(), r.getY(), r.getWidth(), r.getHeight()));
    }

    @Override
    public void visitLine(Line l) {
        Color stroke = toColor(l.getStroke());
        if (stroke != null) {
            g.setColor(stroke);
            g.draw(new Line2D.Double(l.getX1(), l.getY1(), l.getX2(), l.getY2()));
        }
    }

    @Override
    public void visitText(Text t) {
        Color fill = toColor(t.getFill());
        g.setColor(fill != null ? fill : Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, (int) Math.round(t.getFontSize())));
        g.drawString(t.getContent(), (float) t.getX(), (float) t.getY());
    }

    @Override
    public void visitGroup(ShapeGroup group) {
        for (Shape child : group.getChildren()) child.accept(this);
    }

    private void paint(Shape s, java.awt.Shape awtShape) {
        Color fill = toColor(s.getFill());
        if (fill != null) {
            g.setColor(fill);
            g.fill(awtShape);
        }
        Color stroke = toColor(s.getStroke());
        if (stroke != null) {
            g.setColor(stroke);
            g.draw(awtShape);
        }
    }

    /** Accepts colour names from the table above or #rrggbb; "none" means transparent (null). */
    static Color toColor(String name) {
        if (name == null || name.equalsIgnoreCase("none")) return null;
        String key = name.toLowerCase();
        if (NAMED.containsKey(key)) return NAMED.get(key);
        if (key.matches("#[0-9a-f]{6}")) return new Color(Integer.parseInt(key.substring(1), 16));
        return Color.BLACK;   // unknown names still render instead of failing the export
    }
}
