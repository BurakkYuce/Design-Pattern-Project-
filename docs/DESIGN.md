# VectorDraw – Design Documentation

CSE 351 Design Patterns – Term Project, Fall 2026 – Option 1: Vector Drawing and Diagram Editor

## 1. Overview

Drawing simple diagrams (architecture sketches, flowcharts, network layouts) is a common
need, and most of the difficulty in a drawing tool is not the drawing itself but the
**editing**: grouping shapes, copying them, undoing mistakes, going back to an earlier
version, and saving the result in different formats.

VectorDraw is a command-line vector drawing and diagram editor written in Java 17. The
user types commands such as `add rect 40 60 160 60`, `group 1 2`, `stamp database 620 120`,
`undo`, `save v1`, `export svg out.svg`. The editor offers:

- four basic shapes: circle, rectangle, line, text
- nested groups that move, recolour and export as one shape
- unlimited undo/redo for every edit, including group/ungroup, colour changes and restores
- named checkpoints (`save`, `restore`)
- copy/paste, duplicate, and a library of diagram templates that users can extend
- export to SVG, JSON, PNG and HTML, plus a statistics report and a tree listing

**What makes our design different:** (1) a user-extensible template library built on the
Prototype pattern (`template save <name> <id>` turns any drawing into a reusable stamp);
(2) Command and Memento are combined – cheap commands use inverse operations, while
commands whose inverse is hard to compute inherit from `SnapshotCommand`, which uses a
memento for undo; (3) even `restore` is a command, so going back to a checkpoint can itself
be undone.

## 2. Architecture

| Package | Responsibility | Patterns |
|---|---|---|
| `model` | shapes, groups, the drawing document | Composite, Prototype, Memento (Originator), Visitor (Elements) |
| `command` | undoable edit operations and the history | Command |
| `memento` | memento interface and checkpoint caretaker | Memento |
| `prototype` | clipboard and template registry | Prototype |
| `visitor` | SVG, JSON, PNG export, statistics, tree printing | Visitor |
| `cli` | parsing user input, wiring the parts together | (Client) |

Every user action goes through `CommandLineInterface → Editor → CommandHistory → Command →
Drawing`. Read-only operations (export, stats, list) go `CommandLineInterface → Visitor →
Drawing`.

## 3. Design patterns

### 3.1 Composite (structural)

**Problem.** A diagram element such as a "node" is made of a rectangle and a text label;
a "client tier" may contain several nodes. Users must be able to move, recolour, copy,
delete and export such an element exactly like a single shape. Without a common interface,
every operation would need `if (shape is group) { loop over children } else { ... }` checks.

**Solution.** `Shape` is the Component. `Circle`, `Rectangle`, `Line` and `Text` are Leaves.
`ShapeGroup` is the Composite: it holds a `List<Shape>` and forwards `move`, `setFill`,
`setStroke`, `getBounds`, `findById` and `copy` to its children. Because a group is itself
a `Shape`, groups can be nested to any depth. `Drawing` is the client that holds the
top-level shapes.

**Trade-offs.**
- *Alternative considered:* a flat list of shapes with a "group id" field on each shape.
  It is simpler to store but every operation must search for all shapes with the same group
  id, and nested groups become very hard.
- *Why Composite:* clients treat one shape and a group the same way, nesting comes for
  free, and new leaf types are easy to add.
- *Costs:* the Component interface is shared by leaves and composites, so the design is
  less type-safe – for example `getChildren()` exists only on `ShapeGroup`, and some
  commands must check `isGroup()` (transparency vs. safety trade-off; we chose safety by
  keeping child-management methods only in `ShapeGroup`). Group bounds are recomputed on
  every call instead of cached.

### 3.2 Command (behavioral)

**Problem.** Every edit must be undoable and redoable in the correct order, and the
history must be listed (`history`). If the CLI changed the drawing directly, the CLI would
have to remember how to reverse every kind of change.

**Solution.** Each edit is an object implementing `Command` (`execute`, `undo`, `getName`):
`AddShapeCommand`, `DeleteShapeCommand`, `MoveCommand`, `GroupCommand`, `UngroupCommand`,
`EditTextCommand`, `ChangeStyleCommand`, `RestoreSnapshotCommand`. `CommandHistory` is the
Invoker with an undo stack and a redo stack; a new command clears the redo stack. `Drawing`
is the Receiver. `Editor` is the Client that creates the concrete commands. Commands refer
to shapes **by id**, not by object reference, so they keep working after a memento restore
has replaced the shape objects with copies.

**Trade-offs.**
- *Alternative considered:* undo by saving a full copy of the drawing before every edit
  (pure Memento). Simple, but memory grows with drawing size × number of edits.
- *Why Command:* each command stores only what it needs (a move stores just `dx, dy`;
  delete stores the removed shape and its position), the history can be named and listed,
  and new edit types are added without touching the invoker (Open/Closed).
- *Costs:* one class per edit type; each command must implement a correct inverse, which
  is error-prone for structural edits. We avoid that cost with `SnapshotCommand` (see
  Memento): group, ungroup, recolour and restore take their undo from a memento instead of
  a hand-written inverse, while simple edits (add, delete, move, label) keep cheap inverses.

### 3.3 Memento (behavioral)

**Problem.** (a) Users want named checkpoints ("save before I rearrange everything") and to
jump back to them. (b) Some edits have no cheap inverse, e.g. recolouring a group whose
children all had different colours. In both cases we must save the drawing's state
**without exposing its internals** (the shape list and id counter) to other classes.

**Solution.** `Drawing` is the Originator: `createMemento()` deep-copies the shapes and the
id counter into a private nested class `Drawing.Snapshot`, and `restore()` puts them back.
Other classes only see the narrow interface `DrawingMemento` (label, creation time, shape
count), so they can store a memento but not read or change it. `SnapshotManager` is the
Caretaker for named checkpoints. `SnapshotCommand` is a second caretaker: it takes a
memento before `apply()` and restores it in `undo()`; `GroupCommand`,
`UngroupCommand`, `ChangeStyleCommand` and `RestoreSnapshotCommand` inherit from it.

**Trade-offs.**
- *Alternative considered:* making `Drawing`'s fields public, or serialising the drawing to
  JSON and parsing it back. Both break encapsulation or add a lot of code.
- *Why Memento:* the state stays private to `Drawing`; checkpoints are always exact; any
  edit can become undoable without writing an inverse.
- *Costs:* memory – each memento is a deep copy of the whole drawing, so we use it only for
  checkpoints and for the few commands without a simple inverse. Restoring replaces the
  shape objects, which is why all commands must look shapes up by id. A memento restore
  must also never reuse ids (`nextId = max(current, saved)`).
- *Command vs. Memento for undo:* operation-based undo (Command) is cheap but needs a
  correct inverse; state-based undo (Memento) is always correct but costs memory. We use
  both, each where it fits.

### 3.4 Prototype (creational)

**Problem.** Copy/paste, duplicate and diagram templates all need "create a new shape that
is the same as this one". The shape may be a deep group of unknown concrete classes, so the
code cannot simply call `new Circle(...)`. Also, the set of templates should be extendable
at run time by the user.

**Solution.** `Shape.copy()` is the clone operation; each concrete shape uses a private copy
constructor, and `ShapeGroup.copy()` copies its children recursively (deep copy). A copy
has id `0` and gets a fresh id when added to the drawing. `Clipboard` stores a clone at
copy time and returns a new clone on every paste. `PrototypeRegistry` is the prototype
manager: it holds named templates (`node`, `decision`, `database`, `start`, plus user
templates) and `create(name, x, y)` returns a positioned clone. `Drawing.createMemento()`
also reuses `copy()` for its deep copies.

**Trade-offs.**
- *Alternatives considered:* a Factory with a `switch` per template type, or Java's
  `Cloneable`/`Object.clone()`.
- *Why Prototype with copy constructors:* new templates are just data (any shape can be
  registered) instead of new factory code; copy constructors are type-safe and avoid the
  shallow-copy and checked-exception problems of `Object.clone()`.
- *Costs:* every shape class must implement `copy()` correctly; forgetting a field or
  making a shallow copy of a group would create shared, linked shapes (covered by unit
  tests). Deep copies of large groups cost time and memory.

### 3.5 Visitor (behavioral)

**Problem.** The same shape tree must be exported to SVG, JSON and PNG, listed as a tree,
and analysed for statistics, and more formats may follow. Putting `toSvg()`, `toJson()`,
`draw(Graphics2D)` … into every shape class would mix file-format code into the model and
force changes to every shape for each new format.

**Solution.** `ShapeVisitor` declares `visitCircle`, `visitRectangle`, `visitLine`,
`visitText`, `visitGroup`. Each shape's `accept(visitor)` calls the matching method (double
dispatch). Concrete visitors: `SvgExportVisitor` (nested `<g>` for groups),
`JsonExportVisitor` (`children` arrays), `PngExportVisitor` (Java2D rendering),
`HtmlExportVisitor` (HTML page with the SVG and a shape table), `StatisticsVisitor` (counts, area, line length, nesting depth – accumulates state while
visiting), `TreePrintVisitor` (the `list` command). Each visitor decides how to walk into a
group's children, so the Composite and Visitor patterns work together.

**Trade-offs.**
- *Alternatives considered:* export methods inside the shape classes, or `instanceof`
  chains in an exporter class.
- *Why Visitor:* adding an operation (a new export format) is one new class, with no change
  to the shapes; all code for one format lives in one place; the compiler forces each
  visitor to handle every shape type (no forgotten `instanceof` case).
- *Costs:* adding a new **shape type** requires a new method in `ShapeVisitor` and in every
  visitor; visitors need public getters on shapes, which weakens encapsulation a little;
  double dispatch is harder to follow for newcomers.

## 4. Pattern mapping table

| Pattern | Problem it solves | Participant role → class(es) |
|---|---|---|
| **Composite** | Treat single shapes and (nested) groups uniformly | Component → `Shape`; Leaf → `Circle`, `Rectangle`, `Line`, `Text`; Composite → `ShapeGroup`; Client → `Drawing`, commands, visitors |
| **Command** | Undo/redo and history for every edit | Command → `Command`; ConcreteCommand → `AddShapeCommand`, `DeleteShapeCommand`, `MoveCommand`, `GroupCommand`, `UngroupCommand`, `EditTextCommand`, `ChangeStyleCommand`, `RestoreSnapshotCommand` (via `SnapshotCommand`); Invoker → `CommandHistory`; Receiver → `Drawing`; Client → `Editor` |
| **Memento** | Save/restore drawing state without exposing internals; checkpoints and undo for edits without an inverse | Originator → `Drawing`; Memento → `DrawingMemento` (narrow interface), `Drawing.Snapshot` (concrete, wide interface); Caretaker → `SnapshotManager`, `SnapshotCommand` |
| **Prototype** | Copy/paste, duplicate and templates without knowing concrete classes | Prototype → `Shape` (`copy()`); ConcretePrototype → `Circle`, `Rectangle`, `Line`, `Text`, `ShapeGroup`; Prototype manager → `PrototypeRegistry`; Client → `Clipboard`, `Editor` |
| **Visitor** | Add export formats and analyses without changing shape classes | Visitor → `ShapeVisitor`; ConcreteVisitor → `SvgExportVisitor`, `JsonExportVisitor`, `PngExportVisitor`, `HtmlExportVisitor`, `StatisticsVisitor`, `TreePrintVisitor`; Element → `Shape`; ConcreteElement → `Circle`, `Rectangle`, `Line`, `Text`, `ShapeGroup`; ObjectStructure → `Drawing` |

## 5. UML diagrams

PlantUML sources are in [`uml/`](uml/) (`class-diagram.puml`, `seq-*.puml`). The same
diagrams are below in Mermaid, which GitHub renders directly.

### 5.1 Class diagram

```mermaid
classDiagram
  direction TB
  class Shape {
    <<abstract>>
    -int id
    -String stroke
    -String fill
    +move(dx, dy)*
    +getBounds() Bounds*
    +copy() Shape*
    +accept(ShapeVisitor v)*
    +findById(id) Shape
  }
  class Circle
  class Rectangle
  class Line
  class Text
  class ShapeGroup {
    -List~Shape~ children
    +add(Shape)
    +remove(Shape)
    +getChildren() List~Shape~
  }
  class Drawing {
    -List~Shape~ shapes
    -int nextId
    +add(Shape)
    +insert(i, Shape)
    +remove(id) Shape
    +find(id) Shape
    +accept(ShapeVisitor)
    +createMemento(label) DrawingMemento
    +restore(DrawingMemento)
  }
  class Snapshot {
    <<Drawing private nested>>
    -List~Shape~ shapes
    -int nextId
  }
  class DrawingMemento {
    <<interface>>
    +getLabel() String
    +getCreatedAt()
    +getShapeCount() int
  }
  class SnapshotManager {
    -Map~String, DrawingMemento~ snapshots
    +save(name, m)
    +get(name) DrawingMemento
  }
  class Command {
    <<interface>>
    +execute()
    +undo()
    +getName() String
  }
  class CommandHistory {
    -Deque~Command~ undoStack
    -Deque~Command~ redoStack
    +execute(Command)
    +undo() Command
    +redo() Command
  }
  class SnapshotCommand {
    <<abstract>>
    -DrawingMemento before
    -DrawingMemento after
    #apply()*
  }
  class AddShapeCommand
  class DeleteShapeCommand
  class MoveCommand
  class GroupCommand
  class UngroupCommand
  class EditTextCommand
  class ChangeStyleCommand
  class RestoreSnapshotCommand
  class PrototypeRegistry {
    -Map~String, Shape~ prototypes
    +register(name, Shape)
    +create(name, x, y) Shape
  }
  class Clipboard {
    -Shape content
    +copy(Shape)
    +pasteCopy() Shape
  }
  class ShapeVisitor {
    <<interface>>
    +visitCircle(Circle)
    +visitRectangle(Rectangle)
    +visitLine(Line)
    +visitText(Text)
    +visitGroup(ShapeGroup)
  }
  class SvgExportVisitor
  class JsonExportVisitor
  class PngExportVisitor
  class StatisticsVisitor
  class TreePrintVisitor
  class Editor
  class CommandLineInterface

  Shape <|-- Circle
  Shape <|-- Rectangle
  Shape <|-- Line
  Shape <|-- Text
  Shape <|-- ShapeGroup
  ShapeGroup o-- "0..*" Shape : children
  Drawing o-- "0..*" Shape : shapes
  DrawingMemento <|.. Snapshot
  Drawing ..> Snapshot : creates
  SnapshotManager o-- "0..*" DrawingMemento
  Command <|.. AddShapeCommand
  Command <|.. DeleteShapeCommand
  Command <|.. MoveCommand
  Command <|.. EditTextCommand
  Command <|.. SnapshotCommand
  SnapshotCommand <|-- GroupCommand
  SnapshotCommand <|-- UngroupCommand
  SnapshotCommand <|-- ChangeStyleCommand
  SnapshotCommand <|-- RestoreSnapshotCommand
  SnapshotCommand --> DrawingMemento
  CommandHistory o-- "0..*" Command
  AddShapeCommand --> Drawing : receiver
  PrototypeRegistry o-- "0..*" Shape : prototypes
  Clipboard o-- "0..1" Shape
  ShapeVisitor <|.. SvgExportVisitor
  ShapeVisitor <|.. JsonExportVisitor
  ShapeVisitor <|.. PngExportVisitor
  ShapeVisitor <|.. StatisticsVisitor
  ShapeVisitor <|.. TreePrintVisitor
  Shape ..> ShapeVisitor : accept
  CommandLineInterface --> Editor
  Editor --> Drawing
  Editor --> CommandHistory
  Editor --> SnapshotManager
  Editor --> Clipboard
  Editor --> PrototypeRegistry
```

(Every concrete command holds a reference to the `Drawing` receiver; only one arrow is
drawn to keep the diagram readable.)

### 5.2 Sequence diagram – Composite (`move` on a nested group)

```mermaid
sequenceDiagram
  actor User
  participant C as cmd : MoveCommand
  participant D as drawing : Drawing
  participant G as outer : ShapeGroup
  participant G2 as inner : ShapeGroup
  participant R as rect : Rectangle
  participant T as text : Text
  User->>C: execute()
  C->>D: find(25)
  D-->>C: outer
  C->>G: move(0, 30)
  loop for each child
    G->>G2: move(0, 30)
    G2->>R: move(0, 30)
    G2->>T: move(0, 30)
  end
  Note right of G: one call on the group reaches every leaf
```

### 5.3 Sequence diagram – Command (execute, undo, redo)

```mermaid
sequenceDiagram
  actor User
  participant CLI as cli : CommandLineInterface
  participant E as editor : Editor
  participant H as history : CommandHistory
  participant C as cmd : MoveCommand
  participant S as shape : Shape
  User->>CLI: "move 3 10 0"
  CLI->>E: move(3, 10, 0)
  E->>C: new MoveCommand(drawing, 3, 10, 0)
  E->>H: execute(cmd)
  H->>C: execute()
  C->>S: move(10, 0)
  H->>H: undoStack.push(cmd), redoStack.clear()
  User->>CLI: "undo"
  CLI->>E: undo()
  E->>H: undo()
  H->>C: undo()
  C->>S: move(-10, 0)
  H->>H: redoStack.push(cmd)
  User->>CLI: "redo"
  CLI->>E: redo()
  E->>H: redo()
  H->>C: execute()
  C->>S: move(10, 0)
  H->>H: undoStack.push(cmd)
```

### 5.4 Sequence diagram – Memento (checkpoint save and restore)

```mermaid
sequenceDiagram
  actor User
  participant E as editor : Editor
  participant D as drawing : Drawing (Originator)
  participant M as m : Snapshot (Memento)
  participant SM as snapshots : SnapshotManager (Caretaker)
  participant H as history : CommandHistory
  participant R as cmd : RestoreSnapshotCommand
  User->>E: saveSnapshot("v1")
  E->>D: createMemento("v1")
  D->>M: new Snapshot(deep copies, nextId)
  D-->>E: m
  E->>SM: save("v1", m)
  Note over User,SM: user keeps editing
  User->>E: restoreSnapshot("v1")
  E->>SM: get("v1")
  SM-->>E: m
  E->>H: execute(new RestoreSnapshotCommand(drawing, m))
  H->>R: execute()
  R->>D: createMemento("before") (for undo)
  R->>D: restore(m)
  D->>M: read shapes and nextId (only Drawing can)
  D->>D: replace shapes with copies
```

### 5.5 Sequence diagram – Prototype (copy/paste and template stamp)

```mermaid
sequenceDiagram
  actor User
  participant E as editor : Editor
  participant CB as clipboard : Clipboard
  participant PR as registry : PrototypeRegistry
  participant S as src : ShapeGroup
  participant P as proto : ShapeGroup
  participant H as history : CommandHistory
  User->>E: copy(3)
  E->>CB: copy(src)
  CB->>S: copy()
  S-->>CB: deep clone
  User->>E: paste()
  E->>CB: pasteCopy()
  CB->>CB: content.copy()
  CB-->>E: clone
  E->>E: clone.move(20, 20)
  E->>H: execute(new AddShapeCommand(drawing, clone))
  User->>E: stamp("node", 330, 140)
  E->>PR: create("node", 330, 140)
  PR->>P: copy()
  P-->>PR: clone
  PR->>PR: clone.move(to x, y)
  PR-->>E: clone
  E->>H: execute(new AddShapeCommand(drawing, clone))
```

### 5.6 Sequence diagram – Visitor (SVG export, double dispatch)

```mermaid
sequenceDiagram
  actor User
  participant CLI as cli : CommandLineInterface
  participant V as v : SvgExportVisitor
  participant D as drawing : Drawing
  participant G as group : ShapeGroup
  participant R as rect : Rectangle
  participant C as circle : Circle
  User->>CLI: "export svg out.svg"
  CLI->>V: SvgExportVisitor.export(drawing)
  V->>D: accept(v)
  D->>G: accept(v)
  G->>V: visitGroup(group)
  V->>V: write group start tag
  V->>R: accept(v)
  R->>V: visitRectangle(rect)
  V->>V: write rect element and group end tag
  D->>C: accept(v)
  C->>V: visitCircle(circle)
  V->>V: write circle element
  V-->>CLI: SVG text
  CLI->>CLI: write out.svg
```

### 3.6 Keeping the CLI open for extension

The command-line layer does not use `switch` statements to pick a command, an export
format or a shape type. `CommandLineInterface` keeps three lookup tables
(`Map<String, Action>`, `Map<String, Exporter>`, `Map<String, ShapeParser>`) that are filled
by `registerAction`, `registerExporter` and `registerShape`. Adding a new command or export
format means registering one more entry; the dispatch code itself is never modified
(Open/Closed principle). A unit test registers a new command at run time to show this.

## 6. Functional requirements and user interaction

| Requirement | How it is met |
|---|---|
| Basic shapes | `add circle/rect/line/text` |
| Grouping | `group`, `ungroup`, nested groups |
| Undo/redo | `undo`, `redo`, `history` for every editing command |
| Duplication | `copy`/`paste`, `duplicate`, `stamp` templates, `template save` |
| Export formats | `export svg`, `export json`, `export png` |
| Versioning | `save`, `restore`, `snapshots` |
| Errors | invalid input prints `Error: ...` and the session continues; failed commands are not added to the history |

## 7. Testing

37 JUnit 5 tests (`mvn test`), one test class per pattern plus an end-to-end CLI test:

- `CompositeTest` – group bounds, recursive move and recolour, id assignment, validation
- `CommandHistoryTest` – undo/redo of add, move, delete (z-order), group/ungroup, redo stack clearing, failed commands not recorded
- `MementoTest` – exact restore, deep-copy independence, no id reuse, caretaker, memento-based undo of group recolour, id-based commands after restore
- `PrototypeTest` – deep copy of groups, clipboard independence, template placement, user templates
- `VisitorTest` – SVG and JSON output and escaping, statistics, PNG pixels, tree listing
- `CommandLineInterfaceTest` – tokenizer, full workflow through text commands, error messages

## 8. AI tool usage

After our group designed the system architecture and UML diagrams, we used AI (Claude,
Anthropic) as a support tool during implementation and refactoring, as well as to suggest
unit tests and draft the documentation. In particular, the HTML web-page exporter
(`HtmlExportVisitor`) was generated with AI assistance rather than written from scratch by
the team. All group members reviewed, ran, and tested the codebase, and each member can
explain their part of the design and the implementation.
