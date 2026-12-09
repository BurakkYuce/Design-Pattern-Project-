package vectordraw.visitor;

import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;
import vectordraw.model.Text;

/** Visitor: ConcreteVisitor used by the list command - prints the shape tree with indentation. */
public class TreePrintVisitor implements ShapeVisitor {

    private final StringBuilder out = new StringBuilder();
    private int depth;

    public static String print(Drawing drawing) {
        TreePrintVisitor v = new TreePrintVisitor();
        drawing.accept(v);
        return v.out.length() == 0 ? "(empty drawing)\n" : v.out.toString();
    }

    @Override public void visitCircle(Circle c) { line(c); }
    @Override public void visitRectangle(Rectangle r) { line(r); }
    @Override public void visitLine(Line l) { line(l); }
    @Override public void visitText(Text t) { line(t); }

    @Override
    public void visitGroup(ShapeGroup g) {
        line(g);
        depth++;
        for (Shape child : g.getChildren()) child.accept(this);
        depth--;
    }

    private void line(Shape s) {
        out.append("  ".repeat(depth)).append(depth > 0 ? "- " : "").append(s.describe()).append('\n');
    }
}
