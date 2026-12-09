package vectordraw.command;

/**
 * Command: the Command interface. Every user edit is an object that knows how to
 * do and undo itself, so the CommandHistory can offer unlimited undo/redo.
 *
 * Commands refer to shapes by id, not by object reference, so they keep
 * working after a memento restore replaces the shape objects with copies.
 */
public interface Command {

    /** Performs the edit. Throws IllegalArgumentException if it cannot be done. */
    void execute();

    /** Reverts exactly what execute() did. */
    void undo();

    /** Short text shown by the history command, e.g. "move #3 by (10,0)". */
    String getName();
}
