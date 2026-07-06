package org.example;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import static org.example.mylib_h.callfunction;


public class VirtualPinningWithCallback {

    final static Linker linker = Linker.nativeLinker();

    private static final Logger logger
            = LoggerFactory.getLogger(VirtualPinningWithCallback.class);


    public static void sleep12() {
        try {
            Thread.sleep(12000);
            logger.info("done in Java");
        } catch (InterruptedException e) {
        }
    }

    static void main(String[] args) {
        logger.info("Starting VirtualPinning");
        try (Arena arena = Arena.ofShared()) {
            SymbolLookup.libraryLookup("/Users/viktordanylenko/src/c/mylib/libmylib.dylib", arena);
            MethodHandle sleep12Handle = MethodHandles.lookup().findStatic(VirtualPinningWithCallback.class,
                    "sleep12", MethodType.methodType(void.class));

            FunctionDescriptor sleep12Desc = FunctionDescriptor.ofVoid();
            
            MemorySegment sleep12Seg = linker.upcallStub(sleep12Handle,
                    sleep12Desc,
                    arena);

            for (int i = 0; i < 10; i++) {
                Thread.ofVirtual().start(() -> callfunction(sleep12Seg));
            }


            Thread.sleep(80000L);
            logger.info("Main is done");

        } catch (InterruptedException | NoSuchMethodException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
