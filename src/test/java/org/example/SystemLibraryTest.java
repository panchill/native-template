package org.example;

import org.example.nativeapi.Native;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SystemLibraryTest {

    private MathLibrary math;
    private StandardLibrary libc;

    @BeforeEach
    void setUp() {
        math = Native.load("libm.so.6", MathLibrary.class);
        libc = Native.load("libc.so.6", StandardLibrary.class);
    }

    @Test
    void shouldCalculateSquareRoot() {
        assertEquals(4.0, math.sqrt(16), 0.000001);
    }

    @Test
    void shouldCalculatePower() {
        assertEquals(1024.0, math.pow(2, 10), 0.000001);
    }

    @Test
    void shouldCalculateHypotenuse() {
        assertEquals(5.0, math.hypot(3, 4), 0.000001);
    }

    @Test
    void shouldCalculateTrigonometricFunctions() {
        assertEquals(0.0, math.sin(0), 0.000001);
        assertEquals(1.0, math.cos(0), 0.000001);
    }

    @Test
    void shouldReturnAbsoluteValue() {
        assertEquals(42, libc.abs(-42));
        assertEquals(42, libc.abs(42));
        assertEquals(0, libc.abs(0));
    }

    @Test
    void shouldResolveFunctionUsingNativeName() {
        assertEquals(ProcessHandle.current().pid(), libc.getProcessId());
    }

    @Test
    void shouldReturnParentProcessId() {
        assertTrue(libc.getParentProcessId() > 0);
    }

    @Test
    void shouldSupportMultipleLibraries() {
        String path = System.getProperty("example.library");

        ExampleLibrary example = Native.load(path, ExampleLibrary.class);

        assertEquals(4.0, math.sqrt(16), 0.000001);
        assertEquals(42, libc.abs(-42));
        assertEquals(5.0f, example.half(10.0f), 0.000001f);

        assertEquals(9.0, math.sqrt(81), 0.000001);
        assertEquals(100, libc.abs(-100));
        assertEquals(10.0f, example.half(20.0f), 0.000001f);
    }
}