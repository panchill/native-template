package org.example;

import org.example.nativeapi.Native;

public class Main {

    public static void main(String[] args) {
        String path = System.getProperty("example.library");
        ExampleLibrary library = Native.load(path, ExampleLibrary.class);
        System.out.println("=== Example Library ===");
        System.out.println("calculate: " + library.calculate(2, 3.5, 4.0f));
        System.out.println("identity64: " + library.identity64(5_000_000_000L));
        System.out.println("half: " + library.half(-2.5f));
        library.storeValue(42);
        System.out.println("readValue: " + library.readValue());
        System.out.println("=== Repeated calls ===");
        System.out.println("calculate: " + library.calculate(10, 2.0, 3.0f));
        library.storeValue(100);
        System.out.println("readValue: " + library.readValue());

        System.out.println("\n=== Math Library ===");
        MathLibrary math = Native.load("libm.so.6", MathLibrary.class);
        System.out.println("sqrt(16): " + math.sqrt(16));
        System.out.println("pow(2, 10): " + math.pow(2, 10));
        System.out.println("hypot(3, 4): " + math.hypot(3, 4));
        System.out.println("sin(0): " + math.sin(0));
        System.out.println("cos(0): " + math.cos(0));
        System.out.println("\n=== Standard Library ===");
        StandardLibrary libc = Native.load("libc.so.6", StandardLibrary.class);
        System.out.println("abs(-42): " + libc.abs(-42));
        System.out.println("Process ID: " + libc.getProcessId());
        System.out.println("Parent Process ID: " + libc.getParentProcessId());
        System.out.println("\n=== Multiple Libraries ===");
        System.out.println("Example: " + library.half(10.0f));
        System.out.println("Math: " + math.sqrt(81));
        System.out.println("Standard: " + libc.abs(-100));
    }
}