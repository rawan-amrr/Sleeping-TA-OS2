
package utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class SimulationLogger {

    private static final Path LOG_FILE =
            Path.of("simulation.log");

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private SimulationLogger() {
    }

    public static synchronized void log(String message) {
        String entry =
                "[" + LocalDateTime.now().format(FORMATTER) + "] "
                        + message
                        + System.lineSeparator();

        try {
            Files.writeString(
                    LOG_FILE,
                    entry,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println(
                    "Could not write simulation log: "
                            + e.getMessage()
            );
        }
    }
     
    public static synchronized void reset() {
        try {
            Files.writeString(
                    LOG_FILE,
                    "",
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException e) {
            System.err.println(
                    "Could not reset simulation log: "
                            + e.getMessage()
            );
        }
    }
}
