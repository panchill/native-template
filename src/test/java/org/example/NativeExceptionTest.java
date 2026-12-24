package org.example;

import org.example.nativeapi.Native;
import org.example.nativeapi.NativeException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NativeExceptionTest {

    private final String path = System.getProperty("example.library");

    private interface MissingFunctionLibrary {
        int unknownFunction();
    }

    private interface UnsupportedArgumentLibrary {
        int calculate(boolean value);
    }

    private interface UnsupportedReturnLibrary {
        boolean read_value();
    }

    private interface UnsupportedStringReturnLibrary {
        String read_value();
    }

    @Test
    void shouldThrowWhenLibraryDoesNotExist() {
        NativeException exception = assertThrows(
                NativeException.class,
                () -> Native.load("nonexistent_library_12345.so", ExampleLibrary.class)
        );

        assertTrue(exception.getMessage().contains("Failed to load"));
    }

    @Test
    void shouldThrowWhenFunctionDoesNotExist() {
        MissingFunctionLibrary library = Native.load(
                path, MissingFunctionLibrary.class
        );

        NativeException exception = assertThrows(
                NativeException.class,
                () -> library.unknownFunction()
        );

        assertTrue(exception.getMessage().contains("unknownFunction"));
    }

    @Test
    void shouldThrowWhenArgumentTypeIsUnsupported() {
        UnsupportedArgumentLibrary library = Native.load(
                path, UnsupportedArgumentLibrary.class
        );

        NativeException exception = assertThrows(
                NativeException.class,
                () -> library.calculate(true)
        );

        assertTrue(exception.getMessage().contains("boolean"));
    }

    @Test
    void shouldThrowWhenReturnTypeIsUnsupported() {
        UnsupportedReturnLibrary library = Native.load(
                path, UnsupportedReturnLibrary.class
        );

        NativeException exception = assertThrows(
                NativeException.class,
                () -> library.read_value()
        );

        assertTrue(exception.getMessage().contains("boolean"));
    }

    @Test
    void shouldThrowWhenReturnTypeIsString() {
        UnsupportedStringReturnLibrary library = Native.load(
                path, UnsupportedStringReturnLibrary.class
        );

        NativeException exception = assertThrows(
                NativeException.class,
                () -> library.read_value()
        );

        assertTrue(exception.getMessage().contains("java.lang.String"));
    }

    @Test
    void shouldThrowWhenClassIsNotInterface() {
        NativeException exception = assertThrows(
                NativeException.class,
                () -> Native.load(path, String.class)
        );

        assertTrue(exception.getMessage().contains("Expected an interface"));
    }
}