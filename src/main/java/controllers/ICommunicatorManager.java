package controllers;

import communication.Communicator;

public interface ICommunicatorManager {

    void switchCommunicator(Communicator newCommunicator);
    void error(Exception e);
}
