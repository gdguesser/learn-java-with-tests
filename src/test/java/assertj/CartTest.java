package assertj;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CartTest {

    @Test
    void addsItemsAndTotalsTheirPrices() {
        Cart cart = new Cart();
        cart.add(new CartItem("apple", 200));
        cart.add(new CartItem("book", 900));

        assertThat(cart.size()).isEqualTo(2);
        assertThat(cart.total()).isEqualTo(1100);
        assertThat(cart.items())
                .extracting(CartItem::name)
                .containsExactly("apple", "book");
    }

    @Test
    void staysEmptyUntilSomethingIsAdded() {
        Cart cart = new Cart();

        assertThat(cart.items()).isEmpty();
        assertThat(cart.total()).isZero();
    }
}