package org.example;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.foreign.Arena;
import java.lang.foreign.SymbolLookup;

import static org.example.mylib_h.sleep10s;


public class VirtualPinning {


    private static final Logger logger
            = LoggerFactory.getLogger(VirtualPinning.class);

    static void main(String[] args) {
        logger.info("Starting VirtualPinningWithCallback");
        try (Arena arena = Arena.ofShared()) {
            SymbolLookup.libraryLookup("/Users/viktordanylenko/src/c/mylib/libmylib.dylib", arena);
            
            for (int i = 0; i < 10; i++) {
                Thread.ofVirtual().start(() -> {
                    sleep10s();
                    logger.info("sleep 10s done");
                });
            }


            Thread.sleep(80000L);
            logger.info("Main is done");

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
