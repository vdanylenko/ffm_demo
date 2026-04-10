package org.example;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

public class PrintOffHeapMemory {

    static void main() {
        String str = "Sample string";
        try(var arena = Arena.ofConfined()) {
            MemorySegment nativeString = arena.allocateFrom(ValueLayout.JAVA_CHAR,
                    str.toCharArray());

            for(int i = 0; i < str.length(); i++) {
                IO.print(nativeString.get(ValueLayout.JAVA_CHAR, i * 2 ));
            }
        }
    }
}
