package interfaces;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AreaTableTest {

    @Test
    @DisplayName("rectangle has an area a client can use without knowing the concrete type")
    void rectangleArea() {
        Shape rectangle = new Rectangle(3.0, 4.0);

        assertEquals(12.0, rectangle.area(), 0.0001);
    }

    @Test
    void circleArea() {
        Shape circle = new Circle(2.0);

        assertEquals(4 * Math.PI, circle.area(), 0.0001);
    }

    @Test
    @DisplayName("render() formats mixed shapes in a neat column")
    void rendersMixedShapesIntoAColumn() {
        List<Shape> shapes = List.of(new Rectangle(3.0, 4.0), new Circle(2.0));

        String table = AreaTable.render(shapes);

        String expected = String.format("%-12s %.1f%n", "Rectangle", 12.0)
                + String.format("%-12s %.1f%n", "Circle", 4 * Math.PI);
        assertEquals(expected, table);
    }
}