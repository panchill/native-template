package org.example.nativeapi;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

final class NativeStringConverter {

    private NativeStringConverter() {
    }

    static MemorySegment toNativeString(String value, Arena arena) {
        if (value == null) {
            throw new NativeException("String argument cannot be null");
        }

        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (character == '\0') {
                throw new NativeException("String contains a null character");
            }
            if (character > 127) {
                throw new NativeException("String contains non-ASCII characters");
            }
        }
        return arena.allocateFrom(value);
    }
}