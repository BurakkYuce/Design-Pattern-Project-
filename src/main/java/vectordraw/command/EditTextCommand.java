package vectordraw.command;

import vectordraw.model.Drawing;
import vectordraw.model.Text;

/** Command: ConcreteCommand. Changes the content of a text label; undo puts the old text back. */
public class EditTextCommand implements Command {
    private final Drawing drawing;
    private final int id;
    private final String newContent;
    private String oldContent;

    public EditTextCommand(Drawing drawing, int id, String newContent) {
        this.drawing = drawing;
        this.id = id;
        this.newContent = newContent;
    }

    @Override
    public void execute() {
        Text text = target();
        oldContent = text.getContent();
        text.setContent(newContent);
    }

    @Override
    public void undo() {
        target().setContent(oldContent);
    }

    private Text target() {
        if (!(drawing.find(id) instanceof Text text)) throw new IllegalArgumentException("#" + id + " is not a text shape");
        return text;
    }

    @Override
    public String getName() { return "label #" + id + " \"" + newContent + "\""; }
}
