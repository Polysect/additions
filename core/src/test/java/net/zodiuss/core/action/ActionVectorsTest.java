package net.zodiuss.core.action;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class ActionVectorsTest {
    @ParameterizedTest
    @CsvSource({"0,2,3", "1,3,-2", "2,-2,-3", "3,-3,2", "4,2,3", "-1,-3,2", "-4,2,3", "9,3,-2"})
    void rotatesAndWrapsQuarterTurns(int rotation, int expectedX, int expectedZ) {
        assertArrayEquals(new int[] {expectedX, expectedZ}, ActionVectors.rotateHorizontal(2, 3, rotation));
    }
}
