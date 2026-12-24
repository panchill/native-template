package org.example;

import org.example.nativeapi.Native;
import org.example.nativeapi.NativeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NativeStringTest {

    private ExampleLibrary library;

    @BeforeEach
    void setUp() {
        String path = System.getProperty("example.library");
        library = Native.load(path, ExampleLibrary.class);
    }

    @Test
    void shouldHandleAsciiString() {
        assertEquals(5L, library.length("Hello"));
    }

    @Test
    void shouldHandleEmptyString() {
        assertEquals(0L, library.length(""));
    }

    @Test
    void shouldHandleStringWithSpaces() {
        assertEquals(13L, library.length("Hello, World!"));
    }

    @Test
    void shouldRejectNonAsciiCharacters() {
        assertThrows(
                NativeException.class,
                () -> library.length("Привет")
        );
    }

    @Test
    void shouldRejectNullCharacter() {
        assertThrows(
                NativeException.class,
                () -> library.length("Hello\0World")
        );
    }

    @Test
    void shouldRejectNullString() {
        assertThrows(
                NativeException.class,
                () -> library.length(null)
        );
    }
}