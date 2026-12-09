package vectordraw.prototype;

import vectordraw.model.Bounds;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.Circle;
import vectordraw.model.Shape;
import vectordraw.model.ShapeGroup;
import vectordraw.model.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Prototype: Prototype registry (prototype manager). Holds named, ready-made diagram
 * elements ("node", "decision", "database", ...). create() clones a template and moves
 * the clone so that its top-left corner lands at the requested point. Users can register
 * their own templates from any shape on the canvas (the "template save NAME ID" command).
 *
 * Creating objects by cloning means the editor never needs a new ConcreteShape(...)
 * per template type - a new template is just data.
 */
public class PrototypeRegistry {

    private final Map<String, Shape> prototypes = new TreeMap<>();

    // Sizes of the built-in templates (in drawing units, the canvas is 800 x 600).
    // Each template is drawn with its top-left corner at (0, 0); create() moves the clone
    // to the requested position, so these are sizes, not screen positions.
    private static final double NODE_WIDTH = 120;
    private static final double NODE_HEIGHT = 50;
    private static final double DECISION_WIDTH = 100;
    private static final double DECISION_HEIGHT = 60;
    private static final double DB_WIDTH = 90;
    private static final double DB_HEIGHT = 60;
    private static final double DB_LID_GAP = 6;          // the two lines that suggest a cylinder lid
    private static final double DB_LID_TOP = 10;
    private static final double START_RADIUS = 6;
    private static final double LABEL_SIZE = 16;
    private static final double SMALL_LABEL_SIZE = 14;
    private static final double LABEL_PADDING = 12;      // distance of a label from the left edge

    /** Registry pre-loaded with a few diagram building blocks. */
    public static PrototypeRegistry withDefaults() {
        PrototypeRegistry registry = new PrototypeRegistry();
        registry.register("node", node());
        registry.register("decision", decision());
        registry.register("database", database());
        registry.register("start", start());
        return registry;
    }

    /** A box with a label: the basic diagram element. */
    private static Shape node() {
        ShapeGroup node = new ShapeGroup();
        Rectangle box = new Rectangle(0, 0, NODE_WIDTH, NODE_HEIGHT);
        box.setFill("lightyellow");
        node.add(box);
        node.add(new Text(LABEL_PADDING, NODE_HEIGHT * 0.6, "Node", LABEL_SIZE));
        return node;
    }

    /** A diamond (four lines) with a question label, as in flowcharts. */
    private static Shape decision() {
        double midX = DECISION_WIDTH / 2;
        double midY = DECISION_HEIGHT / 2;
        ShapeGroup decision = new ShapeGroup();
        decision.add(new Line(midX, 0, DECISION_WIDTH, midY));                 // top -> right
        decision.add(new Line(DECISION_WIDTH, midY, midX, DECISION_HEIGHT));   // right -> bottom
        decision.add(new Line(midX, DECISION_HEIGHT, 0, midY));                // bottom -> left
        decision.add(new Line(0, midY, midX, 0));                              // left -> top
        decision.add(new Text(midX - 20, midY + 5, "If?", SMALL_LABEL_SIZE));
        return decision;
    }

    /** A box with two lines near the top, which reads as a database cylinder. */
    private static Shape database() {
        ShapeGroup database = new ShapeGroup();
        Rectangle body = new Rectangle(0, 0, DB_WIDTH, DB_HEIGHT);
        body.setFill("lightblue");
        database.add(body);
        database.add(new Line(0, DB_LID_TOP, DB_WIDTH, DB_LID_TOP));
        database.add(new Line(0, DB_LID_TOP + DB_LID_GAP, DB_WIDTH, DB_LID_TOP + DB_LID_GAP));
        database.add(new Text(LABEL_PADDING, DB_HEIGHT * 0.75, "Database", SMALL_LABEL_SIZE));
        return database;
    }

    /** A filled dot: the start point of a flowchart. */
    private static Shape start() {
        Circle dot = new Circle(START_RADIUS, START_RADIUS, START_RADIUS);
        dot.setFill("black");
        return dot;
    }

    /** Stores a clone, so later edits of shape on the canvas do not change the template. */
    public void register(String name, Shape shape) {
        prototypes.put(name, shape.copy());
    }

    /** Clones the template and places the clone's top-left corner at (x, y). */
    public Shape create(String name, double x, double y) {
        Shape prototype = prototypes.get(name);
        if (prototype == null) throw new IllegalArgumentException("unknown template '" + name + "'");
        Shape clone = prototype.copy();
        Bounds b = clone.getBounds();
        clone.move(x - b.minX(), y - b.minY());
        return clone;
    }

    public List<String> describeAll() {
        List<String> lines = new ArrayList<>();
        prototypes.forEach((name, shape) -> lines.add(name + " -> " + shape.getType()
                + " " + (shape instanceof ShapeGroup g ? g.getChildren().size() + " parts, " : "")
                + "size " + vectordraw.model.Fmt.num(shape.getBounds().width()) + "x"
                + vectordraw.model.Fmt.num(shape.getBounds().height())));
        return lines;
    }
}
