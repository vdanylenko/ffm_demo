package org.example;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;

import static org.example.mylib_h.setToFive;

public class AllocatingMemory {
    static {
        System.load("/Users/viktordanylenko/src/c/mylib/libmylib.dylib");
    }

    final static VarHandle INT_HANDLE = ValueLayout.JAVA_INT.varHandle();

    static void main() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment i = arena.allocate(ValueLayout.JAVA_INT, 1);

            IO.println("Before " + i.get(ValueLayout.JAVA_INT, 0));

            INT_HANDLE.set(i, 0L, 42);

            IO.println("Updated " + i.get(ValueLayout.JAVA_INT, 0));

            MemorySegment i1 = arena.allocateFrom(ValueLayout.JAVA_INT, 42);

            setToFive(i);

            IO.println("After: " + i.get(ValueLayout.JAVA_INT, 0));
        }
    }
}
