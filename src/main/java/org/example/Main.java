package org.example;

import org.example.nativeapi.Native;

public class Main {

    public static void main(String[] args) {
        String path = System.getProperty("example.library");

        ExampleLibrary example = Native.load(path, ExampleLibrary.class);
        MathLibrary math = Native.load("libm.so.6", MathLibrary.class);
        StandardLibrary libc = Native.load("libc.so.6", StandardLibrary.class);

        demonstrateExampleLibrary(example);
        demonstrateMathLibrary(math);
        demonstrateStandardLibrary(libc);
    }

    private static void demonstrateExampleLibrary(ExampleLibrary library) {
        System.out.println("=== Example Library ===");

        System.out.println("calculate(2, 3.5, 4.0): " + library.calculate(2, 3.5, 4.0f));
        System.out.println("identity64(5000000000): " + library.identity64(5_000_000_000L));
        System.out.println("half(-2.5): " + library.half(-2.5f));

        library.storeValue(42);

        System.out.println("readValue(): " + library.readValue());
        System.out.println("length(\"Hello\"): " + library.length("Hello"));
        System.out.println("length(\"\"): " + library.length(""));
    }

    private static void demonstrateMathLibrary(MathLibrary math) {
        System.out.println("\n=== Math Library ===");

        System.out.println("sqrt(16): " + math.sqrt(16));
        System.out.println("pow(2, 10): " + math.pow(2, 10));
        System.out.println("hypot(3, 4): " + math.hypot(3, 4));
        System.out.println("sin(0): " + math.sin(0));
        System.out.println("cos(0): " + math.cos(0));
    }

    private static void demonstrateStandardLibrary(StandardLibrary libc) {
        System.out.println("\n=== Standard Library ===");

        System.out.println("abs(-42): " + libc.abs(-42));
        System.out.println("Process ID: " + libc.getProcessId());
        System.out.println("Parent Process ID: " + libc.getParentProcessId());
    }
}