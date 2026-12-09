package vectordraw.command;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Rectangle;
import vectordraw.model.ShapeGroup;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Command: every edit can be undone and redone in order. */
class CommandHistoryTest {

    private Drawing drawing;
    private CommandHistory history;

    @BeforeEach
    void setUp() {
        drawing = new Drawing(200, 200);
        history = new CommandHistory();
    }

    @Test
    void addUndoRedo() {
        Circle c = new Circle(10, 10, 5);
        history.execute(new AddShapeCommand(drawing, c));
        assertEquals(1, drawing.size());

        history.undo();
        assertEquals(0, drawing.size());

        history.redo();
        assertEquals(1, drawing.size());
        assertEquals(1, drawing.getShapes().get(0).getId(), "redo keeps the same id");
    }

    @Test
    void moveIsUndoneByInverseMove() {
        Circle c = new Circle(10, 10, 5);
        history.execute(new AddShapeCommand(drawing, c));
        history.execute(new MoveCommand(drawing, c.getId(), 5, -3));
        assertEquals(15, c.getCx());
        history.undo();
        assertEquals(10, c.getCx());
        assertEquals(10, c.getCy());
    }

    @Test
    void deleteUndoRestoresZOrder() {
        Circle a = new Circle(0, 0, 1);
        Circle b = new Circle(0, 0, 1);
        Circle c = new Circle(0, 0, 1);
        for (Circle s : List.of(a, b, c)) history.execute(new AddShapeCommand(drawing, s));

        history.execute(new DeleteShapeCommand(drawing, b.getId()));
        assertEquals(List.of(a, c), drawing.getShapes());
        history.undo();
        assertEquals(List.of(a, b, c), drawing.getShapes());
    }

    @Test
    void groupAndUngroupAreReversible() {
        Circle a = new Circle(0, 0, 1);
        Rectangle b = new Rectangle(0, 0, 1, 1);
        Circle c = new Circle(0, 0, 1);
        for (var s : List.of(a, b, c)) history.execute(new AddShapeCommand(drawing, s));

        GroupCommand group = new GroupCommand(drawing, List.of(a.getId(), c.getId()));
        history.execute(group);
        int groupId = group.getGroupId();
        assertEquals(2, drawing.size());
        ShapeGroup g = (ShapeGroup) drawing.getTopLevel(groupId);
        assertEquals(List.of(a.getId(), c.getId()), ids(g.getChildren()));
        assertEquals(1, drawing.indexOf(groupId), "group takes the place of its top-most member");

        history.undo();
        assertEquals(List.of(a.getId(), b.getId(), c.getId()), ids(drawing.getShapes()));

        history.redo();
        assertEquals(2, drawing.size());
        assertInstanceOf(ShapeGroup.class, drawing.getTopLevel(groupId), "redo re-creates the group with its old id");

        history.execute(new UngroupCommand(drawing, groupId));
        assertEquals(List.of(b.getId(), a.getId(), c.getId()), ids(drawing.getShapes()));
        history.undo();
        assertEquals(2, drawing.size());
        assertInstanceOf(ShapeGroup.class, drawing.getTopLevel(groupId));
    }

    private static List<Integer> ids(List<? extends vectordraw.model.Shape> shapes) {
        return shapes.stream().map(vectordraw.model.Shape::getId).toList();
    }

    @Test
    void newCommandClearsRedoStack() {
        Circle c = new Circle(0, 0, 1);
        history.execute(new AddShapeCommand(drawing, c));
        history.execute(new MoveCommand(drawing, c.getId(), 1, 1));
        history.undo();
        assertTrue(history.canRedo());
        history.execute(new MoveCommand(drawing, c.getId(), 2, 2));
        assertFalse(history.canRedo());
    }

    @Test
    void failedCommandIsNotRecorded() {
        assertThrows(IllegalArgumentException.class, () -> history.execute(new DeleteShapeCommand(drawing, 42)));
        assertFalse(history.canUndo());
    }

    @Test
    void undoOnEmptyHistoryReturnsNull() {
        assertNull(history.undo());
        assertNull(history.redo());
    }
}
