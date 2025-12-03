package controllers;

public interface IOutgoingSubscriber {
    void update(String sender, String message) throws Exception;
}
