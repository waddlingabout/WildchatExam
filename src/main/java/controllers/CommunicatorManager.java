package controllers;


import communication.Communicator;
import communication.IIncomingSubscriber;
import logging.LoggerClient;

public class CommunicatorManager implements IOutgoingSubscriber {

    // Assignment B: Observer pattern.
    // The controller and the communicators now speak to eachother via observer patterns going both directions

    private Communicator communicator;
    private final LoggerClient log = LoggerClient.getInstance();
    private final IIncomingSubscriber controller;


    public CommunicatorManager(IIncomingSubscriber controller) {
        this.controller = controller;
    }

    public void switchCommunicator(Communicator newCommunicator) {
        //System.out.println("Switched communicator: " + newCommunicator.getClass().getName());

        try {
            if (communicator != null) {

                communicator.removeSubscriber(controller);
                communicator.removeSubscriber(log);
                communicator.stopListen();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        communicator = newCommunicator;

        communicator.addSubscriber(controller);
        communicator.addSubscriber(log);
        communicator.startListen();
    }

    public void error(String message) {
        log.log(message);
    }

    @Override
    public void update(String sender, String message) throws Exception {
        communicator.update(sender, message);
    }
}