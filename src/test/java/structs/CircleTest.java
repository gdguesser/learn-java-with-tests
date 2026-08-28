package structs;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CircleTest {

    @Test
    void calculatesPerimeter() {
        Circle circle = new Circle(10);

        assertEquals(2 * Math.PI * 10, circle.perimeter(), 0.0001);
    }

    @Test
    void calculatesArea() {
        Circle circle = new Circle(10);

        assertEquals(100 * Math.PI, circle.area(), 0.0001);
    }
}