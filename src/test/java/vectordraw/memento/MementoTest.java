package vectordraw.memento;

import org.junit.jupiter.api.Test;
import vectordraw.command.ChangeStyleCommand;
import vectordraw.command.CommandHistory;
import vectordraw.command.MoveCommand;
import vectordraw.command.AddShapeCommand;
import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Rectangle;
import vectordraw.model.ShapeGroup;

import static org.junit.jupiter.api.Assertions.*;

/** Memento: snapshots restore the exact earlier state and are not affected by later edits. */
class MementoTest {

    @Test
    void restoreBringsBackEarlierState() {
        Drawing d = new Drawing(100, 100);
        Circle c = new Circle(10, 10, 5);
        d.add(c);
        DrawingMemento m = d.createMemento("v1");

        c.move(50, 50);
        d.add(new Rectangle(0, 0, 1, 1));
        d.restore(m);

        assertEquals(1, d.size());
        Circle restored = (Circle) d.find(c.getId());
        assertEquals(10, restored.getCx());
    }

    @Test
    void mementoIsADeepCopy() {
        Drawing d = new Drawing(100, 100);
        ShapeGroup g = new ShapeGroup();
        Circle c = new Circle(10, 10, 5);
        g.add(c);
        d.add(g);
        DrawingMemento m = d.createMemento("v1");

        c.setFill("red");        // edit after the snapshot
        d.restore(m);
        assertEquals("none", d.find(c.getId()).getFill());

        d.find(c.getId()).setFill("blue");   // edit after restoring
        d.restore(m);
        assertEquals("none", d.find(c.getId()).getFill(), "restoring must not hand out the memento's own objects");
    }

    @Test
    void idsAreNeverReusedAfterRestore() {
        Drawing d = new Drawing(100, 100);
        DrawingMemento empty = d.createMemento("empty");
        Circle first = new Circle(0, 0, 1);
        d.add(first);
        d.restore(empty);
        Circle second = new Circle(0, 0, 1);
        d.add(second);
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void caretakerKeepsNamedSnapshots() {
        SnapshotManager manager = new SnapshotManager();
        Drawing d = new Drawing(100, 100);
        manager.save("a", d.createMemento("a"));
        assertNotNull(manager.get("a"));
        assertEquals(0, manager.get("a").getShapeCount());
        assertEquals(1, manager.describeAll().size());
    }

    @Test
    void snapshotBasedCommandUndoesGroupRecolour() {
        Drawing d = new Drawing(100, 100);
        CommandHistory h = new CommandHistory();
        Circle a = new Circle(0, 0, 1);
        a.setFill("red");
        Circle b = new Circle(0, 0, 1);
        b.setFill("blue");
        ShapeGroup g = new ShapeGroup();
        g.add(a);
        g.add(b);
        h.execute(new AddShapeCommand(d, g));

        h.execute(new ChangeStyleCommand(d, g.getId(), "green", null));
        assertEquals("green", d.find(a.getId()).getFill());
        h.undo();
        assertEquals("red", d.find(a.getId()).getFill());
        assertEquals("blue", d.find(b.getId()).getFill());
        h.redo();
        assertEquals("green", d.find(b.getId()).getFill());
    }

    @Test
    void idBasedCommandsStillWorkAfterRestoreReplacedObjects() {
        Drawing d = new Drawing(100, 100);
        CommandHistory h = new CommandHistory();
        Circle c = new Circle(10, 10, 1);
        h.execute(new AddShapeCommand(d, c));
        h.execute(new MoveCommand(d, c.getId(), 5, 0));
        h.execute(new ChangeStyleCommand(d, c.getId(), "red", null));
        h.undo();   // restores a memento: the circle object is now a copy
        h.undo();   // the move must still find the shape by id
        assertEquals(10, ((Circle) d.find(c.getId())).getCx());
    }
}
