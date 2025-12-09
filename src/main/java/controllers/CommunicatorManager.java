package controllers;


import communication.Communicator;
import communication.IIncomingSubscriber;
import logging.LoggerClient;

import java.util.Arrays;
import java.util.List;


// Assignment B
// The Communicators and the controller talk to each other via the observer pattern
// all of the work is wired up here.
public class CommunicatorManager implements ICommunicatorManager {


    private Communicator communicator;
    private final LoggerClient log = LoggerClient.getInstance();
    private final List<IIncomingSubscriber> incomingSubscribers;
    private final IOutgoingPublisher outgoingPublisher;

    // If you don't want logging and only the messaging
    public CommunicatorManager(IOutgoingPublisher publisher,IIncomingSubscriber... subscribers) {
        outgoingPublisher = publisher;
        incomingSubscribers = Arrays.asList(subscribers);
    }

    // switching the active communicator
    public void switchCommunicator(Communicator newCommunicator) {

        try {
            if (communicator != null) {

                for(IIncomingSubscriber subscriber : incomingSubscribers) {
                    communicator.removeSubscriber(subscriber);

                }
                outgoingPublisher.removeSubscriber(communicator);
                communicator.stopListen();
            }
        } catch (Exception e) {
            error(e);
        }

        communicator = newCommunicator;

        for(IIncomingSubscriber subscriber : incomingSubscribers) {
            communicator.addSubscriber(subscriber);
        }
        outgoingPublisher.addSubscriber(communicator);
        communicator.startListen();
    }

    public void error(Exception e) {
        log.log(e);
    }

}