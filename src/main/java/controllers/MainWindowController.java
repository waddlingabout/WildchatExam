package controllers;

import communication.*;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import logging.IErrorSubscriber;

/**
 * FXML Controller class
 *
 * @author Marre
 */
public class MainWindowController implements Initializable, IIncomingSubscriber, IOutgoingPublisher, IErrorSubscriber {

    @FXML
    public TextArea txtAreaChat;
    @FXML
    public TextField txtMessage;
    @FXML
    public TextField txtName;
    @FXML
    public ToggleGroup gg;

    private CommunicatorManager communicatorManager;
    private final List<IOutgoingSubscriber> subscribers = new ArrayList<>();

    public void setCommunicatorManager(CommunicatorManager communicatorManager) {

        this.communicatorManager = communicatorManager;
        // I think this should be in the Communication manager. But then the communication manager has to know
        // way too much about the GUI, when in reality it should only know whom to send incoming messages to.
        // So in order to push a dependency out of the manager I put this here. I honestly don't know if spaggeti manager
        // or spaggeti controller is better.
        // This is probably wrong due to the fact the publisher is saying who should listen to it here,
        // but at the same time, if we want to change manager, how can we make sure the new one registers for listening
        // to outgoing and the old one removes itself? Also, the communication manager's constructor would be massive.



        this.communicatorManager.switchCommunicator(new UDPChatCommunicator());
    }

    /**
     * Initializes the controller class.
     *
     * @param url
     * @param rb
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        addRadioButtonListener();
    }

    /**
     * Receive message from user.
     *
     * @param message The received message.
     */
    public void receiveMessage(String message) {
        //Platform.runLater takes you back to the javaFX thread.
        //This is needed in some JVM's depending on how it handles "threading"
        //in the communicator classes.
        Platform.runLater(() -> {
            //Here is the code that actually runs when receivedMessage gets called
            txtAreaChat.setText(txtAreaChat.getText() + "\n" + message);
        });
    }

    /**
     * Inform the user that an error has occurred and exit the application.
     *
     * @param e
     */
    public void error(Exception e) {

        communicatorManager.error(e);

    }

    /**
     * Adds listener for radio buttons in the view.
     */
    private void addRadioButtonListener() {
        gg.selectedToggleProperty().addListener((ObservableValue<? extends Toggle> ov, Toggle t, Toggle t1) -> {
            RadioButton chk = (RadioButton) t1.getToggleGroup().getSelectedToggle(); // Cast object to radio button

            // I am not a Java GUI wizard. I have no clue if this is the "proper way" to access the checkboxes
            // however, I think it is sufficient as this assignment is about the patterns and not the GUI
            switch(chk.getId()){
                case "cbWebSocket" -> communicatorManager.switchCommunicator(new WebSocketCommunicator());
                case "cbUDP" -> communicatorManager.switchCommunicator(new UDPChatCommunicator());
            }

        });
    }

    @FXML
    private void handleSendButton() {
        if (inputValid(txtName.getText(), txtMessage.getText())) {
            this.sendMessage(txtName.getText(), txtMessage.getText());
            txtMessage.setText("");
        }
    }

    private boolean inputValid(String name, String message) {
        if (name.length() == 0) {
            this.showAlert("Please write your name to use the chat", "Fail");
            return false;
        }
        if (message.length() == 0) {
            this.showAlert("Please write a real message.", "Fail");
            return false;
        }
        return true;
    }

    /**
     * Send current message to all users.
     */
    private void sendMessage(String name, String message) {
        try {
            notifySubscribers(name, message);
        } catch (Exception e) {
            this.error(e);
        }
    }

    private void showAlert(String message, String title) {
        //Platform.runLater takes you back to the javaFX thread if needed.
        Platform.runLater(() -> {
            //Here is the code that actually runs when receivedMessage gets called
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setContentText(message);
            alert.setHeaderText(null);

            alert.showAndWait();
        });
    }

    @Override
    public void onError(Exception e) {
        showAlert("An error has occured and the application will close: \n" + e.getMessage(), "Error Error!");
        System.exit(1);
    }
    @Override
    public void update(String message) {
        receiveMessage(message);
    }

    @Override
    public void addSubscriber(IOutgoingSubscriber subscriber) {
        subscribers.add(subscriber);
    }

    @Override
    public void removeSubscriber(IOutgoingSubscriber subscriber) {
        subscribers.remove(subscriber);
    }

    @Override
    public void notifySubscribers(String sender, String message) {
        subscribers.forEach(subscriber -> {
            try {
                subscriber.update(sender,message);
            } catch (Exception e) {
                this.error(e);
            }

        });
    }
}
