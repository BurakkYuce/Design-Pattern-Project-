package vectordraw.visitor;

import vectordraw.model.Circle;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.ShapeGroup;
import vectordraw.model.Text;

/**
 * Visitor: the Visitor interface - one method per concrete shape (ConcreteElement).
 * A new operation over shapes (a new export format, a statistic) is a new class that
 * implements this interface; the shape classes stay unchanged (Open/Closed principle).
 *
 * Visitors decide themselves how to walk into a group: they call
 * child.accept(this) for each child in visitGroup.
 */
public interface ShapeVisitor {
    void visitCircle(Circle circle);

    void visitRectangle(Rectangle rectangle);

    void visitLine(Line line);

    void visitText(Text text);

    void visitGroup(ShapeGroup group);
}
