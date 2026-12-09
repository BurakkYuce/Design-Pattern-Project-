package vectordraw.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Composite: a group must behave like a single shape. */
class CompositeTest {

    @Test
    void groupBoundsAreUnionOfChildren() {
        ShapeGroup g = new ShapeGroup();
        g.add(new Rectangle(10, 10, 20, 20));
        g.add(new Circle(100, 100, 10));
        assertEquals(new Bounds(10, 10, 110, 110), g.getBounds());
    }

    @Test
    void movingAGroupMovesAllNestedChildren() {
        Circle c = new Circle(0, 0, 5);
        ShapeGroup inner = new ShapeGroup();
        inner.add(c);
        Rectangle r = new Rectangle(10, 10, 5, 5);
        ShapeGroup outer = new ShapeGroup();
        outer.add(inner);
        outer.add(r);

        outer.move(3, 4);

        assertEquals(3, c.getCx());
        assertEquals(4, c.getCy());
        assertEquals(13, r.getX());
        assertEquals(14, r.getY());
    }

    @Test
    void styleChangeOnGroupReachesLeaves() {
        Circle c = new Circle(0, 0, 5);
        ShapeGroup g = new ShapeGroup();
        g.add(c);
        g.setFill("red");
        assertEquals("red", c.getFill());
    }

    @Test
    void drawingAssignsIdsRecursivelyAndFindsNestedShapes() {
        Drawing d = new Drawing(100, 100);
        Circle c = new Circle(0, 0, 5);
        ShapeGroup g = new ShapeGroup();
        g.add(c);
        d.add(g);
        assertEquals(1, g.getId());
        assertEquals(2, c.getId());
        assertSame(c, d.find(2));
        assertNull(d.getTopLevel(2), "children are not top-level shapes");
    }

    @Test
    void invalidShapesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Circle(0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Rectangle(0, 0, -1, 5));
        assertThrows(IllegalArgumentException.class, () -> new Text(0, 0, "", 12));
    }
}
