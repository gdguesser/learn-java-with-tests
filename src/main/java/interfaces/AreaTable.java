package interfaces;

import java.util.List;

public final class AreaTable {

    private AreaTable() {
    }

    public static String render(List<Shape> shapes) {
        StringBuilder out = new StringBuilder();
        for (Shape shape : shapes) {
            out.append(String.format("%-12s %.1f%n", shape.name(), shape.area()));
        }
        return out.toString();
    }
}