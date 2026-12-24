package org.example.nativeapi;

import java.lang.foreign.SymbolLookup;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.foreign.Arena;

final class NativeInvocationHandler implements InvocationHandler {

    private static final Linker LINKER = Linker.nativeLinker();
    private final SymbolLookup library;
    private final Map<Method, MethodHandle> cache = new ConcurrentHashMap<>();

    NativeInvocationHandler(SymbolLookup library) {
        this.library = library;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return handleObjectMethod(proxy, method, args);
        }
        MethodHandle handle = cache.computeIfAbsent(method, this::createMethodHandle);
        Object[] arguments = args == null ? new Object[0] : args;
        try (Arena arena = Arena.ofConfined()) {
            Object[] nativeArguments = convertArguments(method, arguments, arena);
            return handle.invokeWithArguments(nativeArguments);
        }
    }

    private Object[] convertArguments(Method method, Object[] args, Arena arena) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Object[] nativeArguments = args.clone();
        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i] == String.class) {
                nativeArguments[i] = NativeStringConverter.toNativeString(
                        (String) args[i], arena
                );
            }
        }
        return nativeArguments;
    }

    private Object handleObjectMethod(Object proxy, Method method, Object[] args) {
        return switch (method.getName()) {
            case "toString" -> "NativeProxy[" + proxy.getClass().getInterfaces()[0].getName() + "]";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == args[0];
            default -> throw new UnsupportedOperationException(method.getName());
        };
    }

    private String getNativeName(Method method) {
        NativeName annotation = method.getAnnotation(NativeName.class);
        if (annotation != null) {
            return annotation.value();
        }
        return method.getName();
    }

    private MethodHandle createMethodHandle(Method method) {
        String functionName = getNativeName(method);
        FunctionDescriptor descriptor = NativeTypeMapper.createDescriptor(method);
        MemorySegment address = library.find(functionName).orElseThrow(() -> new NativeException("Native function not found: " + functionName));
        return LINKER.downcallHandle(address, descriptor);
    }
}