package vectordraw.memento;

import java.time.LocalDateTime;

/**
 * Memento: the narrow interface that caretakers (SnapshotManager and the
 * memento-based commands) see. It reveals only metadata, never the saved shapes,
 * so the Originator's (Drawing) encapsulation is preserved.
 */
public interface DrawingMemento {
    String getLabel();

    LocalDateTime getCreatedAt();

    int getShapeCount();
}
