package org.example;

import org.example.nativeapi.Native;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExampleLibraryTest {

    private ExampleLibrary library;

    @BeforeEach
    void setUp() {
        String path = System.getProperty("example.library");
        library = Native.load(path, ExampleLibrary.class);
    }

    @Test
    void shouldCalculateWithMixedArguments() {
        double result = library.calculate(2, 3.5, 4.0f);

        assertEquals(16.0, result, 0.000001);
    }

    @Test
    void shouldHandleLongOutsideIntRange() {
        long value = 5_000_000_000L;

        assertEquals(value, library.identity64(value));
    }

    @Test
    void shouldHandleFloat() {
        float result = library.half(-2.5f);

        assertEquals(-1.25f, result, 0.000001f);
    }

    @Test
    void shouldStoreAndReadValue() {
        library.storeValue(42);

        assertEquals(42, library.readValue());
    }

    @Test
    void shouldUpdateStoredValue() {
        library.storeValue(10);
        assertEquals(10, library.readValue());

        library.storeValue(100);
        assertEquals(100, library.readValue());
    }

    @Test
    void shouldSupportRepeatedCalls() {
        assertEquals(16.0, library.calculate(2, 3.5, 4.0f), 0.000001);
        assertEquals(11.0, library.calculate(5, 2.0, 3.0f), 0.000001);
        assertEquals(25.0, library.calculate(1, 6.0, 4.0f), 0.000001);
    }
}