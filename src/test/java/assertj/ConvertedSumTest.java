package assertj;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ConvertedSumTest {

    @Test
    void chapterFoursKataAssertedFluently() {
        assertThat(collections.Sum.sum(List.of(1, 2, 3))).isEqualTo(6);
        assertThat(collections.Sum.sumAll(List.of(List.of(1, 2), List.of(3)))).isEqualTo(6);
    }

    @Test
    void sumsAnEmptyCollectionToZero() {
        assertThat(collections.Sum.sum(List.of())).isZero();
    }
}