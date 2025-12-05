package controllers;


import communication.Communicator;
import communication.IIncomingSubscriber;
import logging.ILogger;
import logging.LoggerClient;

import java.util.Arrays;
import java.util.List;


// Assignment B
// The Communicators and the controller talk to each other via the observer pattern
// all of the work is wired up here.
public class CommunicatorManager {


    private Communicator communicator;
    private LoggerClient log = LoggerClient.getInstance();
    private List<IIncomingSubscriber> incomingSubscribers;
    private IOutgoingPublisher outgoingPublisher;

    // If you don't want logging and only the messaging
    public CommunicatorManager(IOutgoingPublisher publisher,IIncomingSubscriber... subscribers) {
        outgoingPublisher = publisher;
        incomingSubscribers = Arrays.asList(subscribers);
    }

    // switching the active communicator
    public void switchCommunicator(Communicator newCommunicator) {
        //System.out.println("Switched communicator: " + newCommunicator.getClass().getName());

        try {
            if (communicator != null) {

                for(IIncomingSubscriber subscriber : incomingSubscribers) {
                    communicator.removeSubscriber(subscriber);

                }
                outgoingPublisher.removeSubscriber(communicator);
                communicator.stopListen();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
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

//    @Override
//    public void update(String sender, String message) {
//        log.log(message);
//
//        communicator.update(sender, message);
//    }
}