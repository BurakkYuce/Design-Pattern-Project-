package vectordraw.memento;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Memento: Caretaker. Keeps named checkpoints of the drawing ("save before-layout",
 * "restore before-layout"). It stores mementos but never looks inside them.
 */
public class SnapshotManager {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Map<String, DrawingMemento> snapshots = new LinkedHashMap<>();

    public void save(String name, DrawingMemento memento) {
        snapshots.remove(name);          // re-saving a name moves it to the end
        snapshots.put(name, memento);
    }

    public DrawingMemento get(String name) {
        return snapshots.get(name);
    }

    public List<String> describeAll() {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, DrawingMemento> e : snapshots.entrySet()) {
            DrawingMemento m = e.getValue();
            lines.add(String.format("%s (%d shapes, saved %s)", e.getKey(), m.getShapeCount(), m.getCreatedAt().format(TIME)));
        }
        return lines;
    }
}
