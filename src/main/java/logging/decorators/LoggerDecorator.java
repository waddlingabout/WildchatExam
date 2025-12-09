package logging.decorators;

import logging.ILogger;

public class LoggerDecorator implements ILogger {
    protected final ILogger source;

    public LoggerDecorator(ILogger source) {
        this.source = source;
    }

    public void log(String date, String message) {
        this.source.log(date,message);
    }
}
