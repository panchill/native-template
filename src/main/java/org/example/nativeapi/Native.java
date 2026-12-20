package org.example.nativeapi;

import java.lang.foreign.Arena;
import java.lang.foreign.SymbolLookup;
import java.lang.reflect.Proxy;

public final class Native {

    private Native() {
    }

    public static <T> T load(String libraryName, Class<T> interfaceClass) {
        if (!interfaceClass.isInterface()) {
            throw new NativeException("Expected an interface: " + interfaceClass.getName());
        }
        Arena arena = Arena.ofAuto();
        SymbolLookup library;
        try {
            library = SymbolLookup.libraryLookup(libraryName, arena);
        } catch (IllegalArgumentException | UnsatisfiedLinkError e) {
            throw new NativeException("Failed to load native library: " + libraryName, e);
        }
        NativeInvocationHandler handler = new NativeInvocationHandler(library);
        Object proxy = Proxy.newProxyInstance(interfaceClass.getClassLoader(), new Class<?>[]{interfaceClass}, handler);
        return interfaceClass.cast(proxy);
    }
}