package logging;

import communication.IIncomingSubscriber;
import controllers.IOutgoingSubscriber;
import logging.decorators.LogDecorator;
import logging.decorators.LogDecoratorConfig;
import org.reflections.Reflections;
import java.lang.reflect.Constructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LoggerClient implements IIncomingSubscriber, IOutgoingSubscriber {


    public static List<LogDecoratorConfig> availableDecorators;

    private ILogger logger = null;

    private static LoggerClient instance;

    public static LoggerClient getInstance() {
        if (instance == null) {
            throw new RuntimeException("LoggerClient has not been initialized");
        }
        else return instance;
    }
    public static void init(ArrayList<String> decorators) {
        if (instance != null) {
            throw new RuntimeException("LoggerClient already initialized");
        }
        else instance =  new LoggerClient(decorators);
    }

    static {
        Reflections reflections = new Reflections("logging.decorators");

        Set<Class<?>> decoratorTypes =
                reflections.getTypesAnnotatedWith(LogDecorator.class);

        availableDecorators = decoratorTypes.stream()
                .map(klass -> new LogDecoratorConfig(
                        klass.getSimpleName(),            // Decorator name
                        logger -> {                     // Creator function
                            try {
                                // Expect a constructor that takes an ILogger
                                Constructor<?> konstruktor = klass.getConstructor(ILogger.class);
                                return (ILogger) konstruktor.newInstance(logger);
                            } catch (Exception e) {
                                throw new RuntimeException("Failed to create decorator: " + klass.getName(), e);
                            }
                        }
                ))
                .toList();
    }


    private LoggerClient(
            ArrayList<String> decorators
    ) {
        logger = buildLogger(decorators);
    }

    private ILogger buildLogger(ArrayList<String> decoratorsToApply) {
        ILogger messageSaver = new Logger();

        for (LogDecoratorConfig config : availableDecorators) {
            if (decoratorsToApply.contains(config.name())) {
                messageSaver = config.creator().apply(messageSaver);
            }
        }

        return messageSaver;
    }

    public void log(String message){
        logger.log(LocalDateTime.now().toString(),message);
    }

    @Override
    public void update(String sender, String message) throws Exception {
        logger.log(LocalDateTime.now().toString(),sender + ": " + message);
    }

    @Override
    public void update(String message) {
        logger.log(LocalDateTime.now().toString(),message);
    }

}
