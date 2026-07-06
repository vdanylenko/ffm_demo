package org.example;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.util.Optional;

import static java.lang.foreign.ValueLayout.JAVA_BYTE;

public class MyFunctionCallManual {

     static void main(String[] args) throws Throwable {

        String str = "Bondy";

        try(var arena = Arena.ofConfined()) {

            MemorySegment nativeStringParameter = arena.allocateFrom(str);

            Optional<MemorySegment> helloAddr = SymbolLookup.libraryLookup(
                            "/Users/viktordanylenko/src/c/mylib/libmylib.dylib", arena)
                    .find("hello");

            var layout = MemoryLayout.sequenceLayout(Long.MAX_VALUE, JAVA_BYTE);

            FunctionDescriptor helloSig = FunctionDescriptor.of(
                    ValueLayout.ADDRESS.withTargetLayout(layout),
                    ValueLayout.ADDRESS.withTargetLayout(layout)
            );

            Linker linker = Linker.nativeLinker();

            MethodHandle helloHandle = linker.downcallHandle(helloAddr.get(), helloSig);

            MemorySegment res = (MemorySegment) helloHandle.invokeExact(nativeStringParameter);

            if (!res.equals(MemorySegment.NULL)) {
                String result = res.getString(0);
                IO.println("My C says: " + result);
            }


        }

     }
}


