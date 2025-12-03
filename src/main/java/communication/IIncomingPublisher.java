package communication;

public interface IIncomingPublisher {
    void addSubscriber(IIncomingSubscriber subscriber);

    void removeSubscriber(IIncomingSubscriber subscriber);

    void notifySubscribers(String message);

}
