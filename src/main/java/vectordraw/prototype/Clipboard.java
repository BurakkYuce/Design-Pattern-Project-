package vectordraw.prototype;

import vectordraw.model.Shape;

/**
 * Prototype: Client. copy() stores a clone of the selected shape; every
 * paste clones the stored prototype again, so pasting twice gives two independent shapes and
 * later edits to the original do not affect the clipboard.
 */
public class Clipboard {
    private Shape content;

    public void copy(Shape shape) {
        content = shape.copy();
    }

    /** Returns a fresh clone of the clipboard content, or null if the clipboard is empty. */
    public Shape pasteCopy() {
        return content == null ? null : content.copy();
    }
}
