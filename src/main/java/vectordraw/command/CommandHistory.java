package vectordraw.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Command: Invoker. Executes commands and keeps two stacks for undo and redo.
 * A new command clears the redo stack (the usual editor behaviour).
 */
public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    /** Executes the command; only successful commands are recorded. */
    public void execute(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

    /** Undoes the last command and returns it, or null if there is nothing to undo. */
    public Command undo() {
        if (undoStack.isEmpty()) return null;
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return command;
    }

    /** Re-executes the last undone command and returns it, or null if there is nothing to redo. */
    public Command redo() {
        if (redoStack.isEmpty()) return null;
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        return command;
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }

    /** Names of the executed commands, oldest first. */
    public List<String> getUndoNames() {
        List<String> names = new ArrayList<>();
        undoStack.descendingIterator().forEachRemaining(c -> names.add(c.getName()));
        return names;
    }

    /** Names of the undone commands, next redo first. */
    public List<String> getRedoNames() {
        List<String> names = new ArrayList<>();
        redoStack.forEach(c -> names.add(c.getName()));
        return names;
    }
}
