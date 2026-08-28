package structs;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RectangleTest {

    @ParameterizedTest(name = "Rectangle({0} x {1}) perimeter = {2}")
    @CsvSource({
            "10, 5, 30",
            "3, 4, 14",
            "1, 1, 4"
    })
    void calculatesPerimeter(double width, double height, double expected) {
        Rectangle rectangle = new Rectangle(width, height);

        assertEquals(expected, rectangle.perimeter(), 0.0001);
    }

    @ParameterizedTest(name = "Rectangle({0} x {1}) area = {2}")
    @CsvSource({
            "10, 5, 50",
            "3, 4, 12",
            "1.5, 2, 3"
    })
    void calculatesArea(double width, double height, double expected) {
        Rectangle rectangle = new Rectangle(width, height);

        assertEquals(expected, rectangle.area(), 0.0001);
    }
}