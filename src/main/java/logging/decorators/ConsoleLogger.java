package logging.decorators;

import logging.ILogger;
@LogDecorator
public class ConsoleLogger extends LoggerDecorator{
    public ConsoleLogger(ILogger source) {
        super(source);
    }

    @Override
    public void log(String date, String message) {
        System.out.println("["+date+"] "+message);
        super.log(date, message);
    }
}
