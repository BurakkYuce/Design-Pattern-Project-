package vectordraw.visitor;

import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;
import vectordraw.model.Text;

import static vectordraw.model.Fmt.num;

/** Visitor: ConcreteVisitor. Builds an SVG document; groups become nested g (group) elements. */
public class SvgExportVisitor implements ShapeVisitor {

    private final StringBuilder out = new StringBuilder();
    private int depth = 1;

    /** Convenience method: visits the whole drawing and returns the SVG text. */
    public static String export(Drawing drawing) {
        SvgExportVisitor visitor = new SvgExportVisitor();
        visitor.out.append(String.format("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\" viewBox=\"0 0 %d %d\">%n",
                drawing.getWidth(), drawing.getHeight(), drawing.getWidth(), drawing.getHeight()));
        visitor.out.append("  <rect width=\"100%\" height=\"100%\" fill=\"white\"/>\n");
        drawing.accept(visitor);
        visitor.out.append("</svg>\n");
        return visitor.out.toString();
    }

    @Override
    public void visitCircle(Circle c) {
        line(String.format("<circle id=\"s%d\" cx=\"%s\" cy=\"%s\" r=\"%s\" %s/>",
                c.getId(), num(c.getCx()), num(c.getCy()), num(c.getRadius()), style(c)));
    }

    @Override
    public void visitRectangle(Rectangle r) {
        line(String.format("<rect id=\"s%d\" x=\"%s\" y=\"%s\" width=\"%s\" height=\"%s\" %s/>",
                r.getId(), num(r.getX()), num(r.getY()), num(r.getWidth()), num(r.getHeight()), style(r)));
    }

    @Override
    public void visitLine(Line l) {
        line(String.format("<line id=\"s%d\" x1=\"%s\" y1=\"%s\" x2=\"%s\" y2=\"%s\" stroke=\"%s\"/>",
                l.getId(), num(l.getX1()), num(l.getY1()), num(l.getX2()), num(l.getY2()), escape(l.getStroke())));
    }

    @Override
    public void visitText(Text t) {
        line(String.format("<text id=\"s%d\" x=\"%s\" y=\"%s\" font-size=\"%s\" font-family=\"sans-serif\" fill=\"%s\">%s</text>",
                t.getId(), num(t.getX()), num(t.getY()), num(t.getFontSize()), escape(t.getFill()), escape(t.getContent())));
    }

    @Override
    public void visitGroup(ShapeGroup g) {
        line("<g id=\"s" + g.getId() + "\">");
        depth++;
        for (Shape child : g.getChildren()) child.accept(this);
        depth--;
        line("</g>");
    }

    private String style(Shape s) {
        return "stroke=\"" + escape(s.getStroke()) + "\" fill=\"" + escape(s.getFill()) + "\"";
    }

    private void line(String text) {
        out.append("  ".repeat(depth)).append(text).append('\n');
    }

    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
