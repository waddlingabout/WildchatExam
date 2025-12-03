package logging.decorators;

import logging.ILogger;

import java.util.function.Function;

public record LogDecoratorConfig(
        String name,
        Function<ILogger, ILogger> creator
) { }
