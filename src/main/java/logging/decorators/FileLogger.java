package logging.decorators;

import logging.ILogger;
import org.controlsfx.control.decoration.Decorator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Random;

// This is basically copied from the SaveMessageToFile thing from the decorator assignment, just to show that you can have two loggers
@LogDecorator
public class FileLogger extends LoggerDecorator {

    public FileLogger(ILogger source) {
        super(source);
    }

    public void log (String date, String message) {
        Path path = getPath();
        try {
            Files.write(path, message.getBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        super.log(date,message);
    }

    private Path getPath() {
        return Paths.get("log-" + timestamp() + ".txt");
    }

    private String timestamp() {
        Random random = new Random();
        return LocalDate.now().format(DateTimeFormatter.ISO_DATE) + "-" + random.nextInt();
    }
}
