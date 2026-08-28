package structs;

public record Rectangle(double width, double height) {

    public double perimeter() {
        return 2 * (width + height);
    }

    public double area() {
        return width * height;
    }
}