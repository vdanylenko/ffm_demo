package org.example;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;

import static org.example.mylib_h.hello;

public class MyFunctionCallLoadIntoArena {

    static void main(String[] args) {
        String str = "John Nash";
        try (var arena = Arena.ofConfined()) {
            SymbolLookup.libraryLookup("/Users/viktordanylenko/src/c/mylib/libmylib.dylib", arena);
            MemorySegment segment = arena.allocateFrom(str);
            MemorySegment res = hello(segment);
            if (!res.equals(MemorySegment.NULL)) {
                String result = res.getString(0);

                IO.println("C says: " + result);
            }
        }
    }
}


