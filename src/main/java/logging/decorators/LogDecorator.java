package logging.decorators;


import java.lang.annotation.*;

// Use only on things extending LoggerDecorator :)

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface LogDecorator { }
