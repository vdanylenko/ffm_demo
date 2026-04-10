package org.example;

import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Fractions {
    static void main() {

        try (Arena arena = Arena.ofShared()) {
            MemoryLayout fractionLayout = MemoryLayout.structLayout(
                    ValueLayout.JAVA_INT.withName("numerator"),
                    ValueLayout.JAVA_INT.withName("denominator")
            );

            long fractionSize = fractionLayout.byteSize();

            int amount = 20;

            // Allocate memory for 20 fractions in a contiguous memory block
            MemorySegment fractionsSegment = arena.allocate(
                    fractionLayout.byteSize() * amount);

            // VarHandles to access the fields
            VarHandle numeratorHandle = fractionLayout.varHandle(MemoryLayout.PathElement.groupElement("numerator"));
            VarHandle denominatorHandle = fractionLayout.varHandle(MemoryLayout.PathElement.groupElement("denominator"));

            // Initialize fractions with sample values (e.g., (1/2), (2/3), etc.)
            for (int i = 0; i < amount; i++) {
                MemorySegment fractionSlice = fractionsSegment.asSlice(i * fractionSize, fractionSize);
                numeratorHandle.set(fractionSlice, 0,  i + 1);
                denominatorHandle.set(fractionSlice, 0, (i + 2));
            }

            for (int i = 0; i < amount; i++) {
                MemorySegment fractionSlice = fractionsSegment.asSlice(i * fractionSize, fractionSize);
                int numerator = (int) numeratorHandle.get(fractionSlice, 0);
                int denominator = (int) denominatorHandle.get(fractionSlice, 0);
                IO.println("Fraction " + i + ": " + numerator + "/" + denominator);
            }
        }
    }
}
