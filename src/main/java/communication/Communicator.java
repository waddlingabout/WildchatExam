package communication;


import controllers.IOutgoingSubscriber;
import logging.LoggerClient;

import java.util.ArrayList;
import java.util.List;

public abstract class Communicator implements IIncomingPublisher, IOutgoingSubscriber {

    final LoggerClient log =  LoggerClient.getInstance();

    // Assignment A:
    // Pattern: Strategy Pattern
    // I have hid the two different communicators behind a common Communicator abstract class which exposes
    // only the functions used in this controller. It is thus possible to switch communicators without the program being
    // mad about it. The setCommunicator function changes the communicator that is used, and is used in the radio btn
    // listener and initialization. The reason for it being an abstract class is that I also wanted to have Observer
    // pattern functionality. There are other ways to solve this, for example making an interface that exposes both
    // observer pattern and regular functionality. I decided this was a neat way of doing it when we are just
    // editing about what essentially is a model<->controller relationship.
    public void startListen() {

    }

    public void stopListen() throws Exception {

    }

    public void sendChat(String sender, String message) throws Exception {

    }

    public void error(Exception e) {
        log.log(e);
    }
    public void update(String sender, String message) {

        try {
            this.sendChat(sender, message);
            log.log(sender+ ": " + message);
        } catch (Exception e)
        {
            log.log(e);
            throw new RuntimeException(e);
        }

    }
    // Observer pattern functions
    private final List<IIncomingSubscriber> subscribers = new ArrayList<>();

    @Override
    public void addSubscriber(IIncomingSubscriber subscriber) { subscribers.add(subscriber); }

    @Override
    public void removeSubscriber(IIncomingSubscriber subscriber) { subscribers.remove(subscriber); }

    @Override
    public void notifySubscribers(String message) {
        subscribers.forEach(subscriber -> subscriber.update(message));
    }
}
