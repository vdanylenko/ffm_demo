package org.example;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class VirtualPinningBase {


    private static final Logger logger
            = LoggerFactory.getLogger(VirtualPinningBase.class);

    public static void sleep12() {
        try {
            Thread.sleep(12000);
            logger.info("done in Java");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void main(String[] args) {

        logger.info("Starting VirtualPinningBase");
        try {
            for (int i = 0; i < 10; i++) {
                Thread.ofVirtual().start(VirtualPinningBase::sleep12);
            }

            Thread.sleep(80000L);
            logger.info("Main is done");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
