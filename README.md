# VectorDraw – CLI Vector Drawing & Diagram Editor

CSE 351 Design Patterns – Term Project (Fall 2026), Option 1: *Vector Drawing and Diagram Editor*.

VectorDraw is a command-line editor for simple vector drawings and box-and-line diagrams.
You create shapes (circles, rectangles, lines, text), group them into nested groups,
copy/paste them, stamp ready-made diagram elements (node, decision, database, start),
undo/redo every edit, save and restore named checkpoints, and export the result to
**SVG, JSON and PNG**.

It uses five design patterns: **Composite, Command, Memento, Prototype and Visitor**.
See [docs/DESIGN.md](docs/DESIGN.md) for the design documentation (pattern explanations,
trade-offs, pattern mapping table and UML diagrams).

## Group

| Member | Part of the project |
|---|---|
| _Burak Yüce_ | Shape model – Composite and Prototype (`model`, `prototype`) |
| _Halil Emre Ünal_ | Editing history – Command and Memento (`command`, `memento`) |
| _Osman Kaya_ | Output and CLI – Visitor exporters, CLI, unit tests (`visitor`, `cli`, `src/test`) |

## Requirements

- JDK 17 or newer (`java -version`)
- Maven 3.8+ to build the jar and run the unit tests (optional: `build.sh` / `build.bat` compile without Maven)

## Build

```bash
mvn package            # compiles, runs the 37 unit tests, creates target/vector-editor.jar
mvn test               # tests only
```

Without Maven:

```bash
./build.sh             # Linux/macOS  -> classes in ./build
build.bat              # Windows
java -cp build vectordraw.cli.Main
```

## Run

```bash
java -jar target/vector-editor.jar                     # interactive mode
java -jar target/vector-editor.jar examples/demo.txt   # run the demo script
```

The demo script builds a small system-architecture diagram, uses every pattern, and writes
`out/diagram.svg`, `out/diagram.json` and `out/diagram.png`.
`examples/demo-output.txt` shows the expected console output and `examples/sample-output/` the exported files.

## Commands

| Command | What it does | Pattern |
|---|---|---|
| `add circle <cx> <cy> <r>` | add a circle | Command |
| `add rect <x> <y> <w> <h>` | add a rectangle | Command |
| `add line <x1> <y1> <x2> <y2>` | add a line (connector) | Command |
| `add text <x> <y> "<text>" [size]` | add a text label | Command |
| `move <id> <dx> <dy>` | move a shape or a whole group | Command + Composite |
| `delete <id>` | delete a top-level shape | Command |
| `group <id> <id> [...]` | group shapes (groups can be nested) | Command + Composite |
| `ungroup <id>` | dissolve a group | Command + Composite |
| `color <id> <fill> [stroke]` | change colours (`red`, `#ff8800`, `none`, …) | Command + Memento |
| `label <id> "<text>"` | change the text of a label | Command |
| `undo` / `redo` / `history` | undo, redo, show the command history | Command |
| `copy <id>` / `paste` | copy a shape to the clipboard, paste a clone | Prototype |
| `duplicate <id> [dx dy]` | clone a shape in one step | Prototype |
| `template list` | list diagram templates | Prototype |
| `template save <name> <id>` | register any shape as a new template | Prototype |
| `stamp <template> <x> <y>` | place a clone of a template | Prototype |
| `save <name>` / `restore <name>` / `snapshots` | named checkpoints; `restore` can be undone | Memento |
| `list` | print the shape tree | Visitor |
| `stats` | counts per type, total area, line length, nesting depth | Visitor |
| `export svg\|json\|png\|html <file>` | export the drawing (HTML = SVG + shape table) | Visitor |
| `run <file>` / `help` / `exit` | run a script, help, quit | – |

Lines starting with `#` in scripts are comments. Ids are shown after each `add`, `paste`,
`stamp` and in `list`.

### Short example

```text
draw> add rect 40 60 160 60
Added #1 rect (40,60) 160x60 stroke=black fill=none
draw> add text 60 98 "Web Client" 18
Added #2 text (60,98) "Web Client" size=18 color=black
draw> group 1 2
Created group #3.
draw> stamp database 620 120
Stamped 'database' as #4.
draw> move 3 0 30
Moved #3.
draw> undo
Undone: move #3 by (0,30)
draw> export svg out/diagram.svg
Exported SVG to out/diagram.svg
```

## Project structure

```
src/main/java/vectordraw/
  model/      Shape, Circle, Rectangle, Line, Text, ShapeGroup, Drawing   (Composite, Prototype, Memento originator)
  command/    Command, CommandHistory and the concrete commands            (Command)
  memento/    DrawingMemento, SnapshotManager                              (Memento)
  prototype/  Clipboard, PrototypeRegistry                                 (Prototype)
  visitor/    ShapeVisitor + SVG / JSON / PNG / statistics / tree visitors (Visitor)
  cli/        Main, CommandLineInterface, Editor
src/test/java/vectordraw/   JUnit 5 tests, one class per pattern + CLI end-to-end test
docs/DESIGN.md              design documentation
docs/uml/                   PlantUML sources of the class and sequence diagrams
examples/demo.txt           demo script used in the video
```

## AI tool usage

See the "AI tool usage" section in [docs/DESIGN.md](docs/DESIGN.md#8-ai-tool-usage).
