package org.example.nativeapi;

import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.FunctionDescriptor;
import java.lang.reflect.Method;

final class NativeTypeMapper {

    private NativeTypeMapper() {
    }

    static MemoryLayout toLayout(Class<?> type) {
        if (type == int.class) {
            return ValueLayout.JAVA_INT;
        }
        if (type == long.class) {
            return ValueLayout.JAVA_LONG;
        }
        if (type == float.class) {
            return ValueLayout.JAVA_FLOAT;
        }
        if (type == double.class) {
            return ValueLayout.JAVA_DOUBLE;
        }
        throw new NativeException("Unsupported native type: " + type.getTypeName());
    }

    private static MemoryLayout toArgumentLayout(Class<?> type) {
        if (type == String.class) {
            return ValueLayout.ADDRESS;
        }

        return toLayout(type);
    }

    static FunctionDescriptor createDescriptor(Method method) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        MemoryLayout[] argumentLayouts = new MemoryLayout[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            argumentLayouts[i] = toArgumentLayout(parameterTypes[i]);
        }

        Class<?> returnType = method.getReturnType();

        if (returnType == void.class) {
            return FunctionDescriptor.ofVoid(argumentLayouts);
        }

        return FunctionDescriptor.of(toLayout(returnType), argumentLayouts);
    }
}