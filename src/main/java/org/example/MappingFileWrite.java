package org.example;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.util.Random;

import static java.nio.file.StandardOpenOption.*;

public class MappingFileWrite {

    static final MemoryLayout POINT_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_INT.withName("id"),
            ValueLayout.JAVA_FLOAT.withName("temp")
    ).withName("data");

    final static VarHandle POINT_ID_VH = POINT_LAYOUT.arrayElementVarHandle(
            MemoryLayout.PathElement.groupElement("id")
    ).withInvokeExactBehavior();

    final static VarHandle POINT_TEMP_VH = POINT_LAYOUT.arrayElementVarHandle(
            MemoryLayout.PathElement.groupElement("temp")
    ).withInvokeExactBehavior();

    private static final Random RANDOM = new Random();

    static void main() {
        try (var arena = Arena.ofConfined()) {

            Path path = Path.of("data.bin");
            try (var out = FileChannel.open(path, CREATE,
                    WRITE, READ)) {


                var offset = 0L;
                var size = 1000_000_000L * POINT_LAYOUT.byteSize();

                var segment =
                        out.map(FileChannel.MapMode.READ_WRITE,
                                offset, size, arena);


                for (long index = 0; index < 1_000_000_000; index++) {
                    var id = RANDOM.nextInt(0, 400);
                    var temp = (float) RANDOM.nextGaussian(20 + (id % 100), 10);

                    POINT_ID_VH.set(segment, 0L, index, id);
                    POINT_TEMP_VH.set(segment, 0L, index, temp);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }


    }


}
