package org.example;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

import static org.example.mylib_h.hello;

public class MyFunctionCall {

    static {
        System.load("/Users/viktordanylenko/src/c/mylib/libmylib.dylib");
    }

     static void main(String[] args) {
        String str = "John";
        try(var arena = Arena.ofConfined()) {
            MemorySegment segment = arena.allocateFrom(str);
            MemorySegment res = hello(segment);
            if (!res.equals(MemorySegment.NULL)) {
                String result = res.getString(0);

                IO.println("C says: " + result);
            }
        }
     }
}


