package interfaces;

public record Rectangle(double width, double height) implements Shape {

    @Override
    public String name() {
        return "Rectangle";
    }

    @Override
    public double area() {
        return width * height;
    }
}