package com.example.hellolab;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests from the handout (parts B and C) plus the Task 2 test for main.
 */
public class AppTest {

    private App newApp;

    @BeforeEach
    public void setup() {
        newApp = new App();
    }

    @Test
    public void testArray() {
        int[] expected = {7, 0, -3};
        int[] actual = {newApp.add(2, 5), newApp.add(0, 0), newApp.add(2, -5)};
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testAddBasic() {
        assertEquals(7, newApp.add(2, 5));
        assertEquals(0, newApp.add(0, 0));
        assertEquals(-3, newApp.add(2, -5));
    }

    @Test
    public void testCommutativeness() {
        assertEquals(newApp.add(2, 5), newApp.add(5, 2));
    }

    /** Task 2: main was the only untested method; running it brings coverage to 100%. */
    @Test
    public void testMain() {
        assertDoesNotThrow(() -> App.main(new String[] {}));
    }
}
