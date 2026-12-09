package vectordraw.visitor;

import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;
import vectordraw.model.Text;

import java.util.Map;
import java.util.TreeMap;

/**
 * Visitor: ConcreteVisitor that accumulates state while visiting - counts shapes per type,
 * total filled area, total line length and maximum group nesting depth. It shows that a
 * non-export operation fits the same structure.
 */
public class StatisticsVisitor implements ShapeVisitor {

    private final Map<String, Integer> counts = new TreeMap<>();
    private double totalArea;
    private double totalLineLength;
    private int depth;
    private int maxDepth;

    public static StatisticsVisitor of(Drawing drawing) {
        StatisticsVisitor v = new StatisticsVisitor();
        drawing.accept(v);
        return v;
    }

    @Override
    public void visitCircle(Circle c) {
        count(c);
        totalArea += Math.PI * c.getRadius() * c.getRadius();
    }

    @Override
    public void visitRectangle(Rectangle r) {
        count(r);
        totalArea += r.getWidth() * r.getHeight();
    }

    @Override
    public void visitLine(Line l) {
        count(l);
        totalLineLength += l.getLength();
    }

    @Override
    public void visitText(Text t) {
        count(t);
    }

    @Override
    public void visitGroup(ShapeGroup g) {
        count(g);
        depth++;
        maxDepth = Math.max(maxDepth, depth);
        for (Shape child : g.getChildren()) child.accept(this);
        depth--;
    }

    private void count(Shape s) {
        counts.merge(s.getType(), 1, Integer::sum);
    }

    public Map<String, Integer> getCounts() { return counts; }
    public int getCount(String type) { return counts.getOrDefault(type, 0); }
    public double getTotalArea() { return totalArea; }
    public double getTotalLineLength() { return totalLineLength; }
    public int getMaxGroupDepth() { return maxDepth; }
}
