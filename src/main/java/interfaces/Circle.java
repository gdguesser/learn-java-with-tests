package interfaces;

public record Circle(double radius) implements Shape {

    @Override
    public String name() {
        return "Circle";
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}