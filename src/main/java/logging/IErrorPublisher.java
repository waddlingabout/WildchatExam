package logging;

public interface IErrorPublisher {

    void addSubscriber(IErrorSubscriber subscriber) ;


    void removeSubscriber(IErrorSubscriber subscriber);


    void notifySubscribers(Exception e) ;
}
