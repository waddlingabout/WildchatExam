package controllers;

public interface IOutgoingPublisher {
    void addSubscriber(IOutgoingSubscriber subscriber);

    void removeSubscriber(IOutgoingSubscriber subscriber);

    void notifySubscribers(String sender, String message) throws Exception;
}
