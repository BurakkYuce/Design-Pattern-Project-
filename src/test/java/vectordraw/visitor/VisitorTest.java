package vectordraw.visitor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vectordraw.model.Circle;
import vectordraw.model.Drawing;
import vectordraw.model.Line;
import vectordraw.model.Rectangle;
import vectordraw.model.ShapeGroup;
import vectordraw.model.Text;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

/** Visitor: each operation walks the whole Composite tree. */
class VisitorTest {

    private Drawing drawing;

    @BeforeEach
    void setUp() {
        drawing = new Drawing(200, 100);
        Rectangle r = new Rectangle(10, 10, 20, 10);
        r.setFill("red");
        ShapeGroup g = new ShapeGroup();
        g.add(r);
        g.add(new Text(12, 60, "A<B \"q\"", 8));
        drawing.add(g);
        drawing.add(new Line(0, 0, 3, 4));
        drawing.add(new Circle(100, 50, 10));
    }

    @Test
    void svgContainsNestedGroupAndEscapedText() {
        String svg = SvgExportVisitor.export(drawing);
        assertTrue(svg.startsWith("<svg"));
        assertTrue(svg.contains("<g id=\"s1\">"));
        assertTrue(svg.contains("<rect id=\"s2\" x=\"10\" y=\"10\" width=\"20\" height=\"10\" stroke=\"black\" fill=\"red\"/>"));
        assertTrue(svg.contains("A&lt;B &quot;q&quot;"));
        assertTrue(svg.contains("<circle id=\"s5\" cx=\"100\" cy=\"50\" r=\"10\""));
        assertTrue(svg.trim().endsWith("</svg>"));
    }

    @Test
    void jsonHasChildrenAndEscapedStrings() {
        String json = JsonExportVisitor.export(drawing);
        assertTrue(json.contains("\"type\": \"group\", \"children\": ["));
        assertTrue(json.contains("\"text\": \"A<B \\\"q\\\"\""));
        assertTrue(json.contains("\"type\": \"line\", \"x1\": 0, \"y1\": 0, \"x2\": 3, \"y2\": 4"));
        assertEquals(json.chars().filter(ch -> ch == '{').count(), json.chars().filter(ch -> ch == '}').count());
        assertEquals(json.chars().filter(ch -> ch == '[').count(), json.chars().filter(ch -> ch == ']').count());
    }

    @Test
    void jsonOfEmptyDrawing() {
        assertTrue(JsonExportVisitor.export(new Drawing(10, 10)).contains("\"shapes\": []"));
    }

    @Test
    void statisticsCountNestedShapes() {
        StatisticsVisitor stats = StatisticsVisitor.of(drawing);
        assertEquals(1, stats.getCount("group"));
        assertEquals(1, stats.getCount("rect"));
        assertEquals(1, stats.getCount("text"));
        assertEquals(200 + Math.PI * 100, stats.getTotalArea(), 1e-9);
        assertEquals(5, stats.getTotalLineLength(), 1e-9);
        assertEquals(1, stats.getMaxGroupDepth());
    }

    @Test
    void pngRendersFilledShape() {
        BufferedImage image = PngExportVisitor.render(drawing);
        assertEquals(200, image.getWidth());
        assertEquals(0xFF0000, image.getRGB(20, 15) & 0xFFFFFF, "inside the red rectangle");
        assertEquals(0xFFFFFF, image.getRGB(190, 90) & 0xFFFFFF, "background stays white");
    }

    @Test
    void htmlContainsSvgAndOneRowPerShape() {
        String html = HtmlExportVisitor.export(drawing);
        assertTrue(html.contains("<svg"));
        assertEquals(5, html.split("<tr><td>", -1).length - 1, "5 shapes = 5 table rows");
    }

    @Test
    void treePrintIndentsChildren() {
        String tree = TreePrintVisitor.print(drawing);
        assertTrue(tree.contains("#1 group"));
        assertTrue(tree.contains("  - #2 rect"));
    }
}
