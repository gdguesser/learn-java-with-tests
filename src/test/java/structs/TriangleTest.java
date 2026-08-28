package structs;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TriangleTest {

    @Test
    void calculatesPerimeter() {
        Triangle triangle = new Triangle(3, 4, 5);

        assertEquals(12, triangle.perimeter(), 0.0001);
    }

    @Test
    void calculatesAreaWithHeronsFormula() {
        Triangle triangle = new Triangle(3, 4, 5);

        assertEquals(6, triangle.area(), 0.0001);
    }
}