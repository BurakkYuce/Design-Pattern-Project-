package vectordraw.visitor;

import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;
import vectordraw.model.Text;

import java.util.ArrayList;
import java.util.List;

import static vectordraw.model.Fmt.num;

/**
 * Visitor: ConcreteVisitor. Serialises the drawing to JSON; a group becomes an object with a
 * "children" array. Each visit adds one JSON object to the list that is currently being built.
 */
public class JsonExportVisitor implements ShapeVisitor {

    private List<String> current = new ArrayList<>();   // JSON objects of the list being built
    private int depth = 1;                               // nesting level of that list

    public static String export(Drawing drawing) {
        JsonExportVisitor v = new JsonExportVisitor();
        drawing.accept(v);
        return "{\n  \"width\": " + drawing.getWidth()
                + ",\n  \"height\": " + drawing.getHeight()
                + ",\n  \"shapes\": " + array(v.current, 1) + "\n}\n";
    }

    @Override
    public void visitCircle(Circle c) {
        add(c, "\"cx\": " + num(c.getCx()) + ", \"cy\": " + num(c.getCy()) + ", \"r\": " + num(c.getRadius()));
    }

    @Override
    public void visitRectangle(Rectangle r) {
        add(r, "\"x\": " + num(r.getX()) + ", \"y\": " + num(r.getY())
                + ", \"width\": " + num(r.getWidth()) + ", \"height\": " + num(r.getHeight()));
    }

    @Override
    public void visitLine(Line l) {
        add(l, "\"x1\": " + num(l.getX1()) + ", \"y1\": " + num(l.getY1())
                + ", \"x2\": " + num(l.getX2()) + ", \"y2\": " + num(l.getY2()));
    }

    @Override
    public void visitText(Text t) {
        add(t, "\"x\": " + num(t.getX()) + ", \"y\": " + num(t.getY())
                + ", \"text\": " + quote(t.getContent()) + ", \"fontSize\": " + num(t.getFontSize()));
    }

    @Override
    public void visitGroup(ShapeGroup g) {
        List<String> parent = current;
        current = new ArrayList<>();             // collect the children into their own list
        depth++;
        for (Shape child : g.getChildren()) child.accept(this);
        String children = array(current, depth);
        depth--;
        current = parent;
        current.add("{\"id\": " + g.getId() + ", \"type\": \"group\", \"children\": " + children + "}");
    }

    private void add(Shape s, String fields) {
        current.add("{\"id\": " + s.getId() + ", \"type\": " + quote(s.getType()) + ", " + fields
                + ", \"stroke\": " + quote(s.getStroke()) + ", \"fill\": " + quote(s.getFill()) + "}");
    }

    /** Joins JSON items into an indented array. */
    private static String array(List<String> items, int depth) {
        if (items.isEmpty()) return "[]";
        String indent = "  ".repeat(depth + 1);
        return "[\n" + indent + String.join(",\n" + indent, items) + "\n" + "  ".repeat(depth) + "]";
    }

    /** JSON string literal with the characters that must be escaped. */
    static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"")
                       .replace("\n", "\\n").replace("\t", "\\t") + "\"";
    }
}
