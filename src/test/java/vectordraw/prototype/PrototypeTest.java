package vectordraw.prototype;

import org.junit.jupiter.api.Test;
import vectordraw.model.Bounds;
import vectordraw.model.Circle;
import vectordraw.model.Rectangle;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;

import static org.junit.jupiter.api.Assertions.*;

/** Prototype: copies are deep and independent of their source. */
class PrototypeTest {

    @Test
    void copyKeepsStateButGetsNoId() {
        Circle c = new Circle(5, 6, 7);
        c.setFill("red");
        Circle copy = (Circle) c.copy();
        assertNotSame(c, copy);
        assertEquals(5, copy.getCx());
        assertEquals(7, copy.getRadius());
        assertEquals("red", copy.getFill());
        assertEquals(0, copy.getId());
    }

    @Test
    void groupCopyIsDeep() {
        Rectangle r = new Rectangle(0, 0, 10, 10);
        ShapeGroup g = new ShapeGroup();
        g.add(r);
        ShapeGroup copy = (ShapeGroup) g.copy();

        copy.move(100, 0);

        assertEquals(0, r.getX(), "moving the copy must not move the original's children");
        assertNotSame(r, copy.getChildren().get(0));
    }

    @Test
    void clipboardPastesIndependentClones() {
        Clipboard clipboard = new Clipboard();
        Circle original = new Circle(0, 0, 1);
        clipboard.copy(original);
        original.move(50, 50);                  // later edit of the original

        Shape first = clipboard.pasteCopy();
        Shape second = clipboard.pasteCopy();
        assertNotSame(first, second);
        assertEquals(0, ((Circle) first).getCx(), "clipboard keeps the state at copy time");
    }

    @Test
    void registryPlacesTemplateCloneAtRequestedPoint() {
        PrototypeRegistry registry = PrototypeRegistry.withDefaults();
        Shape node = registry.create("node", 200, 300);
        Bounds b = node.getBounds();
        assertEquals(200, b.minX());
        assertEquals(300, b.minY());
        Shape other = registry.create("node", 0, 0);
        assertNotEquals(node.getBounds(), other.getBounds(), "each create returns a new clone");
    }

    @Test
    void userTemplateIsNotChangedByLaterEdits() {
        PrototypeRegistry registry = new PrototypeRegistry();
        Rectangle r = new Rectangle(0, 0, 10, 10);
        registry.register("box", r);
        r.setFill("red");
        assertEquals("none", registry.create("box", 0, 0).getFill());
    }

    @Test
    void unknownTemplateFails() {
        assertThrows(IllegalArgumentException.class, () -> new PrototypeRegistry().create("nope", 0, 0));
    }
}
