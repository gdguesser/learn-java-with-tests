package assertj;

import java.util.ArrayList;
import java.util.List;

public final class Cart {

    private final List<CartItem> items = new ArrayList<>();

    public void add(CartItem item) {
        items.add(item);
    }

    public List<CartItem> items() {
        return List.copyOf(items);
    }

    public int size() {
        return items.size();
    }

    public int total() {
        return items.stream().mapToInt(CartItem::price).sum();
    }
}