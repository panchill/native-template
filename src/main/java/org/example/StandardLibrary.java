package org.example;

import org.example.nativeapi.NativeName;

public interface StandardLibrary {
    int abs(int value);

    @NativeName("getpid")
    int getProcessId();

    @NativeName("getppid")
    int getParentProcessId();
}