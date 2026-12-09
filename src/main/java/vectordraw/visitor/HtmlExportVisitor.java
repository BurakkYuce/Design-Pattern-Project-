package vectordraw.visitor;

import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;
import vectordraw.model.Text;

/**
 * Visitor: ConcreteVisitor. Builds an HTML page: the drawing (re-using the SVG visitor)
 * plus a table that lists every shape. Adding this format needed no change in any
 * shape class - only this new class (Open/Closed principle).
 */
public class HtmlExportVisitor implements ShapeVisitor {

    private final StringBuilder rows = new StringBuilder();
    private int depth;

    public static String export(Drawing drawing) {
        HtmlExportVisitor v = new HtmlExportVisitor();
        drawing.accept(v);
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                <meta charset="UTF-8">
                <title>VectorDraw export</title>
                <style>
                  body { font-family: sans-serif; margin: 24px; background: #f4f4f4; }
                  .canvas { background: white; border: 1px solid #ccc; display: inline-block; }
                  table { border-collapse: collapse; margin-top: 16px; background: white; }
                  td, th { border: 1px solid #ccc; padding: 4px 10px; text-align: left; }
                </style>
                </head>
                <body>
                <h1>VectorDraw export</h1>
                <div class="canvas">
                """ + SvgExportVisitor.export(drawing) + """
                </div>
                <table>
                <tr><th>Id</th><th>Type</th><th>Details</th></tr>
                """ + v.rows + """
                </table>
                </body>
                </html>
                """;
    }

    @Override public void visitCircle(Circle c) { row(c); }
    @Override public void visitRectangle(Rectangle r) { row(r); }
    @Override public void visitLine(Line l) { row(l); }
    @Override public void visitText(Text t) { row(t); }

    @Override
    public void visitGroup(ShapeGroup g) {
        row(g);
        depth++;
        for (Shape child : g.getChildren()) child.accept(this);
        depth--;
    }

    private void row(Shape s) {
        rows.append("<tr><td>").append(s.getId())
            .append("</td><td>").append("&nbsp;&nbsp;".repeat(depth)).append(s.getType())
            .append("</td><td>").append(SvgExportVisitor.escape(s.describe()))
            .append("</td></tr>\n");
    }
}
