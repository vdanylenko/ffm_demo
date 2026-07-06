package org.example;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.util.Random;
import java.util.stream.Collectors;

import static java.nio.file.StandardOpenOption.READ;

public class MappingFileRead {

    static final MemoryLayout POINT_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT.withName("id"),
            ValueLayout.JAVA_FLOAT.withName("temp")
    ).withName("data");

    final static VarHandle POINT_ID_VH = POINT_LAYOUT.varHandle(
            MemoryLayout.PathElement.groupElement("id")
    ).withInvokeExactBehavior();

    final static VarHandle POINT_TEMP_VH = POINT_LAYOUT.varHandle(
            MemoryLayout.PathElement.groupElement("temp")
    ).withInvokeExactBehavior();

    private static final Random RANDOM = new Random();

    static void main() {
        try (var arena = Arena.ofShared()) {

            Path path = Path.of("data.bin");
            try (var out = FileChannel.open(path, READ)) {

                var offset = 0L;
                var size = 1000_000_000L * POINT_LAYOUT.byteSize();

                var segment = out.map(FileChannel.MapMode.READ_ONLY,
                        offset, size, arena);


                var map = segment.elements(POINT_LAYOUT)
                        .parallel()
                        .collect(
                                Collectors.groupingBy(s -> (int) POINT_ID_VH.get(s, 0L),
                                        Collectors.averagingDouble(t -> (float) POINT_TEMP_VH.get(t, 0L))));

                System.out.println(map);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }


    }


}
