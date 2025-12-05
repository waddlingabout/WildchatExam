package logging;

import logging.decorators.LogDecorator;
import logging.decorators.LogDecoratorConfig;
import org.reflections.Reflections;
import java.lang.reflect.Constructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;



public class LoggerClient implements IErrorPublisher {

    private static LoggerClient instance = null;

    public static LoggerClient getInstance() {
        if (instance == null) {
            throw new RuntimeException("LoggerClient has not been initialized");
        }
        return instance;
    }
    public static LoggerClient setInstance(String... decorators) {
        if(instance != null) {
            throw new RuntimeException("LoggerClient instance has already been initialized");
        }
        LoggerClient.instance = new LoggerClient(decorators);
        return getInstance();
    }
    // Subscribers for when errors happen
    private final List<IErrorSubscriber> subscribers = new ArrayList<>();

    @Override
    public void addSubscriber(IErrorSubscriber subscriber) { subscribers.add(subscriber); }

    @Override
    public void removeSubscriber(IErrorSubscriber subscriber) { subscribers.remove(subscriber); }

    @Override
    public void notifySubscribers(Exception e) {
        subscribers.forEach(subscriber -> subscriber.onError(e));
    }

    // The logger to use for logging messages
    private ILogger logger = null;

    // A list of all available decorator classes
    public static List<LogDecoratorConfig> availableDecorators;

    // Using reflection to find all the classes with a tag
    static {
        // Get a reflections object looking in the decorators package
        Reflections reflections = new Reflections("logging.decorators");
        // Look for @LogDecorator
        Set<Class<?>> decoratorTypes =
                reflections.getTypesAnnotatedWith(LogDecorator.class);

        // Fill the available decorators
        availableDecorators = decoratorTypes.stream()
                .map(klass -> new LogDecoratorConfig(
                        //Name
                        klass.getSimpleName(),
                        // put in the constructor in the dictionary
                        logger -> {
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
    // Create the client with a list of the decorators that are to be used
    private LoggerClient(String... decorators) {
        logger = buildLogger(Arrays.asList(decorators));

    }

    // Build the logger
    private ILogger buildLogger(List<String> decoratorsToApply) {
        ILogger logger = new Logger();

        for (LogDecoratorConfig config : availableDecorators) {
            if (decoratorsToApply.contains(config.name())) {
                logger = config.creator().apply(logger);
            }
        }

        return logger;
    }

    // Log a message
    public void log(String message){
        logger.log(LocalDateTime.now().toString(),message);
    }
    //Log errors properly
    public void log(Exception e){
        logger.log(LocalDateTime.now().toString(),"ERROR: " + e.getMessage());
        notifySubscribers(e);
    }


}
